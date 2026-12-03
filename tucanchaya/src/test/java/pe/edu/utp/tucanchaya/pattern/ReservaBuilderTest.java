package pe.edu.utp.tucanchaya.pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.utp.tucanchaya.model.Cancha;
import pe.edu.utp.tucanchaya.model.Disponibilidad;
import pe.edu.utp.tucanchaya.model.Promocion;
import pe.edu.utp.tucanchaya.model.Reserva;
import pe.edu.utp.tucanchaya.model.Usuario;
import pe.edu.utp.tucanchaya.model.enums.EstadoCancha;
import pe.edu.utp.tucanchaya.model.enums.EstadoDisponibilidad;
import pe.edu.utp.tucanchaya.model.enums.EstadoReserva;
import pe.edu.utp.tucanchaya.pattern.builder.ReservaBuilder;
import pe.edu.utp.tucanchaya.pattern.strategy.SelectorTarifa;

class ReservaBuilderTest {

    private Usuario usuario;
    private Disponibilidad bloqueLunes10;

    @BeforeEach
    void preparar() {
        usuario = new Usuario("Luis", "Ramos", "luis@correo.pe", "hash", "999");
        Cancha cancha = new Cancha("Cancha 1", 14, new BigDecimal("100.00"), EstadoCancha.ACTIVA);
        bloqueLunes10 = new Disponibilidad(LocalDate.of(2026, 12, 7), LocalTime.of(10, 0),
                LocalTime.of(11, 0), EstadoDisponibilidad.DISPONIBLE);
        bloqueLunes10.setCancha(cancha);
    }

    @Test
    void construyeReservaPendienteConDetalleYTotal() {
        Reserva reserva = new ReservaBuilder(new SelectorTarifa())
                .conUsuario(usuario)
                .agregarBloque(bloqueLunes10)
                .build();

        assertThat(reserva.getEstado()).isEqualTo(EstadoReserva.PENDIENTE);
        assertThat(reserva.getCodigo()).startsWith("RES-");
        assertThat(reserva.getDetalles()).hasSize(1);
        // 100.00 + 5 % de cargo por servicio
        assertThat(reserva.getTotal()).isEqualByComparingTo("105.00");
    }

    @Test
    void aplicaLaPromocionCuandoSeIndica() {
        Promocion promo = new Promocion("PROMO10", "10 %", new BigDecimal("10"),
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(1));

        Reserva reserva = new ReservaBuilder(new SelectorTarifa())
                .conUsuario(usuario)
                .agregarBloque(bloqueLunes10)
                .conPromocion(promo)
                .build();

        // 100 - 10 % = 90; 90 + 5 % = 94.50
        assertThat(reserva.getTotal()).isEqualByComparingTo("94.50");
    }

    @Test
    void exigeUsuarioYAlMenosUnBloque() {
        assertThatThrownBy(() -> new ReservaBuilder(new SelectorTarifa()).agregarBloque(bloqueLunes10).build())
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new ReservaBuilder(new SelectorTarifa()).conUsuario(usuario).build())
                .isInstanceOf(IllegalStateException.class);
    }
}
