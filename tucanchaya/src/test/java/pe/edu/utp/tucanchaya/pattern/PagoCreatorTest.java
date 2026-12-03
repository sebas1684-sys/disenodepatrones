package pe.edu.utp.tucanchaya.pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import pe.edu.utp.tucanchaya.exception.ReglaNegocioException;
import pe.edu.utp.tucanchaya.model.MetodoPago;
import pe.edu.utp.tucanchaya.model.Pago;
import pe.edu.utp.tucanchaya.model.Reserva;
import pe.edu.utp.tucanchaya.model.enums.EstadoPago;
import pe.edu.utp.tucanchaya.pattern.factory.PagoCreator;
import pe.edu.utp.tucanchaya.pattern.factory.PagoCreatorRegistry;
import pe.edu.utp.tucanchaya.pattern.factory.PagoTarjetaCreator;

class PagoCreatorTest {

    private final PagoCreatorRegistry registry = new PagoCreatorRegistry();

    @Test
    void elRegistroEligeElCreadorSegunElMetodo() {
        assertThat(registry.obtener("tarjeta")).isInstanceOf(PagoTarjetaCreator.class);
    }

    @Test
    void cadaCreadorGeneraSuPropiaReferencia() {
        Reserva reserva = new Reserva();
        reserva.setTotal(new BigDecimal("105.00"));
        MetodoPago metodo = new MetodoPago("Tarjeta", "Pago simulado", true);

        Pago porTarjeta = registry.obtener("Tarjeta").registrarPago(reserva, metodo);
        Pago enEfectivo = registry.obtener("Efectivo").registrarPago(reserva, metodo);

        assertThat(porTarjeta.getReferencia()).startsWith("TAR-");
        assertThat(enEfectivo.getReferencia()).startsWith("EFE-");
        assertThat(porTarjeta.getEstado()).isEqualTo(EstadoPago.COMPLETADO);
        assertThat(porTarjeta.getMonto()).isEqualByComparingTo("105.00");
    }

    @Test
    void rechazaMetodosSinProcesador() {
        assertThatThrownBy(() -> registry.obtener("Bitcoin")).isInstanceOf(ReglaNegocioException.class);
    }
}
