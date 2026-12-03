package pe.edu.utp.tucanchaya.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.tucanchaya.dto.PagoRequest;
import pe.edu.utp.tucanchaya.exception.RecursoNoEncontradoException;
import pe.edu.utp.tucanchaya.exception.ReglaNegocioException;
import pe.edu.utp.tucanchaya.model.MetodoPago;
import pe.edu.utp.tucanchaya.model.Pago;
import pe.edu.utp.tucanchaya.model.Reserva;
import pe.edu.utp.tucanchaya.model.enums.EstadoReserva;
import pe.edu.utp.tucanchaya.pattern.factory.PagoCreator;
import pe.edu.utp.tucanchaya.pattern.factory.PagoCreatorRegistry;
import pe.edu.utp.tucanchaya.repository.MetodoPagoRepository;
import pe.edu.utp.tucanchaya.repository.PagoRepository;
import pe.edu.utp.tucanchaya.service.PagoService;
import pe.edu.utp.tucanchaya.service.ReservaService;

/**
 * Implementación de {@link pe.edu.utp.tucanchaya.service.PagoService}. Usa Factory Method para procesar el pago según el método elegido y confirma la reserva.
 */
@Service
public class PagoServiceImpl implements PagoService {

    private final PagoRepository pagoRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final ReservaService reservaService;
    private final PagoCreatorRegistry creatorRegistry;

    public PagoServiceImpl(PagoRepository pagoRepository, MetodoPagoRepository metodoPagoRepository,
                           ReservaService reservaService, PagoCreatorRegistry creatorRegistry) {
        this.pagoRepository = pagoRepository;
        this.metodoPagoRepository = metodoPagoRepository;
        this.reservaService = reservaService;
        this.creatorRegistry = creatorRegistry;
    }

    @Override
    @Transactional
    public Pago pagar(PagoRequest request) {
        Reserva reserva = reservaService.buscarPorId(request.reservaId());
        if (reserva.getEstado() != EstadoReserva.PENDIENTE) {
            throw new ReglaNegocioException("Solo se pueden pagar reservas pendientes");
        }
        if (pagoRepository.findByReservaId(reserva.getId()).isPresent()) {
            throw new ReglaNegocioException("La reserva ya tiene un pago registrado");
        }

        MetodoPago metodo = metodoPagoRepository.findById(request.metodoPagoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Método de pago no encontrado: " + request.metodoPagoId()));
        if (!Boolean.TRUE.equals(metodo.getActivo())) {
            throw new ReglaNegocioException("El método de pago " + metodo.getNombre() + " no está activo");
        }

        PagoCreator creator = creatorRegistry.obtener(metodo.getNombre());
        Pago pago = pagoRepository.save(creator.registrarPago(reserva, metodo));
        reservaService.confirmar(reserva.getId());
        return pago;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MetodoPago> listarMetodosActivos() {
        return metodoPagoRepository.findByActivoTrue();
    }
}
