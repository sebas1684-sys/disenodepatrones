package pe.edu.utp.tucanchaya.service.impl;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.tucanchaya.dto.CrearReservaRequest;
import pe.edu.utp.tucanchaya.exception.RecursoNoEncontradoException;
import pe.edu.utp.tucanchaya.exception.ReglaNegocioException;
import pe.edu.utp.tucanchaya.model.DetalleReserva;
import pe.edu.utp.tucanchaya.model.Disponibilidad;
import pe.edu.utp.tucanchaya.model.Reserva;
import pe.edu.utp.tucanchaya.model.Usuario;
import pe.edu.utp.tucanchaya.model.enums.EstadoCancha;
import pe.edu.utp.tucanchaya.model.enums.EstadoDisponibilidad;
import pe.edu.utp.tucanchaya.model.enums.EstadoPago;
import pe.edu.utp.tucanchaya.model.enums.EstadoReserva;
import pe.edu.utp.tucanchaya.pattern.builder.ReservaBuilder;
import pe.edu.utp.tucanchaya.pattern.observer.EventoReserva;
import pe.edu.utp.tucanchaya.pattern.observer.ReservaSubject;
import pe.edu.utp.tucanchaya.pattern.singleton.ConfiguracionSistema;
import pe.edu.utp.tucanchaya.pattern.strategy.SelectorTarifa;
import pe.edu.utp.tucanchaya.repository.DisponibilidadRepository;
import pe.edu.utp.tucanchaya.repository.PagoRepository;
import pe.edu.utp.tucanchaya.repository.ReservaRepository;
import pe.edu.utp.tucanchaya.service.PromocionService;
import pe.edu.utp.tucanchaya.service.ReservaService;
import pe.edu.utp.tucanchaya.service.UsuarioService;

/**
 * Orquesta la creación, confirmación y cancelación de reservas usando
 * Singleton (reglas), Builder (armado), Strategy/Decorator (precio) y Observer (eventos).
 */
@Service
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final DisponibilidadRepository disponibilidadRepository;
    private final PagoRepository pagoRepository;
    private final UsuarioService usuarioService;
    private final PromocionService promocionService;
    private final SelectorTarifa selectorTarifa;
    private final ReservaSubject publicador;

    public ReservaServiceImpl(ReservaRepository reservaRepository,
                              DisponibilidadRepository disponibilidadRepository,
                              PagoRepository pagoRepository,
                              UsuarioService usuarioService,
                              PromocionService promocionService,
                              SelectorTarifa selectorTarifa,
                              ReservaSubject publicador) {
        this.reservaRepository = reservaRepository;
        this.disponibilidadRepository = disponibilidadRepository;
        this.pagoRepository = pagoRepository;
        this.usuarioService = usuarioService;
        this.promocionService = promocionService;
        this.selectorTarifa = selectorTarifa;
        this.publicador = publicador;
    }

    @Override
    @Transactional
    public Reserva crear(CrearReservaRequest request) {
        ConfiguracionSistema config = ConfiguracionSistema.getInstance();
        LinkedHashSet<Long> ids = new LinkedHashSet<>(request.disponibilidadIds());
        if (ids.size() > config.getMaxBloquesPorReserva()) {
            throw new ReglaNegocioException(
                    "Una reserva admite como máximo " + config.getMaxBloquesPorReserva() + " bloques");
        }

        Usuario usuario = usuarioService.buscarPorId(request.usuarioId());
        ReservaBuilder builder = new ReservaBuilder(selectorTarifa).conUsuario(usuario);

        for (Long id : ids) {
            Disponibilidad bloque = disponibilidadRepository.findById(id)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Disponibilidad no encontrada: " + id));
            validarBloque(bloque);
            builder.agregarBloque(bloque);
        }

        if (request.codigoPromocion() != null && !request.codigoPromocion().isBlank()) {
            builder.conPromocion(promocionService.validarVigente(request.codigoPromocion()));
        }

        Reserva reserva = reservaRepository.save(builder.build());
        publicador.notificar(reserva, EventoReserva.CREADA);
        return reserva;
    }

    @Override
    @Transactional(readOnly = true)
    public Reserva buscarPorId(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> listarPorUsuario(Long usuarioId) {
        return reservaRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }

    @Override
    @Transactional
    public Reserva confirmar(Long id) {
        Reserva reserva = buscarPorId(id);
        if (reserva.getEstado() != EstadoReserva.PENDIENTE) {
            throw new ReglaNegocioException("Solo se pueden confirmar reservas pendientes");
        }
        reserva.setEstado(EstadoReserva.CONFIRMADA);
        reservaRepository.save(reserva);
        publicador.notificar(reserva, EventoReserva.CONFIRMADA);
        return reserva;
    }

    @Override
    @Transactional
    public Reserva cancelar(Long id) {
        Reserva reserva = buscarPorId(id);
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new ReglaNegocioException("La reserva ya está cancelada");
        }

        int horasMinimas = ConfiguracionSistema.getInstance().getHorasMinimasCancelacion();
        LocalDateTime primerBloque = reserva.getDetalles().stream()
                .map(DetalleReserva::getDisponibilidad)
                .map(d -> LocalDateTime.of(d.getFecha(), d.getHoraInicio()))
                .min(LocalDateTime::compareTo)
                .orElseThrow();
        if (LocalDateTime.now().plusHours(horasMinimas).isAfter(primerBloque)) {
            throw new ReglaNegocioException(
                    "Solo se puede cancelar con al menos " + horasMinimas + " horas de anticipación");
        }

        reserva.setEstado(EstadoReserva.CANCELADA);
        reservaRepository.save(reserva);
        pagoRepository.findByReservaId(reserva.getId()).ifPresent(pago -> {
            if (pago.getEstado() == EstadoPago.COMPLETADO) {
                pago.setEstado(EstadoPago.REEMBOLSADO);
                pagoRepository.save(pago);
            }
        });
        publicador.notificar(reserva, EventoReserva.CANCELADA);
        return reserva;
    }

    /** Reglas que debe cumplir cada bloque antes de entrar a la reserva. */
    private void validarBloque(Disponibilidad bloque) {
        if (bloque.getCancha().getEstado() != EstadoCancha.ACTIVA) {
            throw new ReglaNegocioException("La cancha " + bloque.getCancha().getNombre() + " no está activa");
        }
        if (bloque.getEstado() != EstadoDisponibilidad.DISPONIBLE) {
            throw new ReglaNegocioException("El horario " + bloque.getFecha() + " "
                    + bloque.getHoraInicio() + " ya no está disponible");
        }
        if (LocalDateTime.of(bloque.getFecha(), bloque.getHoraInicio()).isBefore(LocalDateTime.now())) {
            throw new ReglaNegocioException("No se puede reservar un horario que ya pasó");
        }
    }
}
