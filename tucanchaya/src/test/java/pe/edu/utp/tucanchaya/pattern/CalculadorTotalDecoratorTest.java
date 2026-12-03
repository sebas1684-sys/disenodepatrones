package pe.edu.utp.tucanchaya.pattern;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import pe.edu.utp.tucanchaya.model.DetalleReserva;
import pe.edu.utp.tucanchaya.model.Promocion;
import pe.edu.utp.tucanchaya.pattern.decorator.CalculadorTotal;
import pe.edu.utp.tucanchaya.pattern.decorator.CargoServicioDecorator;
import pe.edu.utp.tucanchaya.pattern.decorator.DescuentoPromocionDecorator;
import pe.edu.utp.tucanchaya.pattern.decorator.TotalBase;

class CalculadorTotalDecoratorTest {

    private final List<DetalleReserva> detalles = List.of(
            new DetalleReserva(new BigDecimal("100.00"), new BigDecimal("100.00")),
            new DetalleReserva(new BigDecimal("100.00"), new BigDecimal("100.00")));

    private final Promocion promo10 = new Promocion("PROMO10", "10 %", new BigDecimal("10"),
            LocalDate.now().minusDays(1), LocalDate.now().plusDays(1));

    @Test
    void totalBaseSumaLosSubtotales() {
        assertThat(new TotalBase(detalles).calcular()).isEqualByComparingTo("200.00");
    }

    @Test
    void descuentoReduceElMontoEnvuelto() {
        CalculadorTotal total = new DescuentoPromocionDecorator(new TotalBase(detalles), promo10);

        assertThat(total.calcular()).isEqualByComparingTo("180.00");
    }

    @Test
    void decoradoresSeCombinanEnCadena() {
        CalculadorTotal total = new CargoServicioDecorator(
                new DescuentoPromocionDecorator(new TotalBase(detalles), promo10));

        // 200 - 10 % = 180; 180 + 5 % de cargo por servicio = 189
        assertThat(total.calcular()).isEqualByComparingTo("189.00");
        assertThat(total.descripcion()).contains("descuento PROMO10").contains("cargo por servicio");
    }
}
