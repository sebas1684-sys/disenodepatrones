package pe.edu.utp.tucanchaya.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.tucanchaya.dto.CrearReservaRequest;
import pe.edu.utp.tucanchaya.dto.PagoRequest;
import pe.edu.utp.tucanchaya.exception.ReglaNegocioException;
import pe.edu.utp.tucanchaya.model.Cancha;
import pe.edu.utp.tucanchaya.model.Disponibilidad;
import pe.edu.utp.tucanchaya.model.MetodoPago;
import pe.edu.utp.tucanchaya.model.Pago;
import pe.edu.utp.tucanchaya.model.Reserva;
import pe.edu.utp.tucanchaya.model.Usuario;
import pe.edu.utp.tucanchaya.model.enums.EstadoDisponibilidad;
import pe.edu.utp.tucanchaya.model.enums.EstadoPago;
import pe.edu.utp.tucanchaya.model.enums.EstadoReserva;
import pe.edu.utp.tucanchaya.repository.UsuarioRepository;

/**
 * Prueba de integración del flujo completo con H2 y los datos de ejemplo de DataInitializer.
 * Cada prueba se revierte al terminar (@Transactional).
 */
@SpringBootTest
@Transactional
class ReservaServiceIntegrationTest {

    @Autowired
    private ReservaService reservaService;
    @Autowired
    private PagoService pagoService;
    @Autowired
    private CanchaService canchaService;
    @Autowired
    private DisponibilidadService disponibilidadService;
    @Autowired
    private NotificacionService notificacionService;
    @Autowired
    private UsuarioRepository usuarioRepository;

    private Usuario cliente;
    private Disponibilidad bloque;

    @BeforeEach
    void preparar() {
        cliente = usuarioRepository.findByCorreo("cliente@tucanchaya.pe").orElseThrow();
        Cancha cancha = canchaService.listarCanchas(null).get(0);
        // Dentro de 3 días: siempre es futuro y respeta la anticipación mínima para cancelar
        List<Disponibilidad> bloques = disponibilidadService.listar(cancha.getId(), LocalDate.now().plusDays(3));
        bloque = bloques.get(5);
    }

    private Reserva reservar() {
        return reservaService.crear(new CrearReservaRequest(cliente.getId(), List.of(bloque.getId()), null));
    }

    @Test
    void crearReservaBloqueaElHorarioYNotificaAlUsuario() {
        Reserva reserva = reservar();

        assertThat(reserva.getEstado()).isEqualTo(EstadoReserva.PENDIENTE);
        assertThat(bloque.getEstado()).isEqualTo(EstadoDisponibilidad.RESERVADA);
        assertThat(notificacionService.listarPorUsuario(cliente.getId())).hasSize(1);
    }

    @Test
    void noPermiteReservarDosVecesElMismoHorario() {
        reservar();

        assertThatThrownBy(this::reservar).isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("ya no está disponible");
    }

    @Test
    void pagarConfirmaLaReserva() {
        Reserva reserva = reservar();
        MetodoPago tarjeta = pagoService.listarMetodosActivos().stream()
                .filter(m -> m.getNombre().equals("Tarjeta")).findFirst().orElseThrow();

        Pago pago = pagoService.pagar(new PagoRequest(reserva.getId(), tarjeta.getId()));

        assertThat(pago.getEstado()).isEqualTo(EstadoPago.COMPLETADO);
        assertThat(reservaService.buscarPorId(reserva.getId()).getEstado()).isEqualTo(EstadoReserva.CONFIRMADA);
    }

    @Test
    void cancelarLiberaElHorarioYReembolsaElPago() {
        Reserva reserva = reservar();
        MetodoPago efectivo = pagoService.listarMetodosActivos().stream()
                .filter(m -> m.getNombre().equals("Efectivo")).findFirst().orElseThrow();
        Pago pago = pagoService.pagar(new PagoRequest(reserva.getId(), efectivo.getId()));

        Reserva cancelada = reservaService.cancelar(reserva.getId());

        assertThat(cancelada.getEstado()).isEqualTo(EstadoReserva.CANCELADA);
        assertThat(bloque.getEstado()).isEqualTo(EstadoDisponibilidad.DISPONIBLE);
        assertThat(pago.getEstado()).isEqualTo(EstadoPago.REEMBOLSADO);
    }

    @Test
    void laPromocionVigenteReduceElTotal() {
        Reserva sinPromo = reservar();
        reservaService.cancelar(sinPromo.getId());

        Reserva conPromo = reservaService.crear(
                new CrearReservaRequest(cliente.getId(), List.of(bloque.getId()), "tucancha10"));

        assertThat(conPromo.getTotal()).isLessThan(sinPromo.getTotal());
    }
}
