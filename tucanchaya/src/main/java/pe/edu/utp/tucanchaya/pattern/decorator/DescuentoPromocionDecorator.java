package pe.edu.utp.tucanchaya.pattern.decorator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import pe.edu.utp.tucanchaya.model.Promocion;

/**
 * Decorador que descuenta el porcentaje de una {@link Promocion} al monto envuelto.
 */
public class DescuentoPromocionDecorator extends CalculadorDecorator {

    private final Promocion promocion;

    public DescuentoPromocionDecorator(CalculadorTotal envuelto, Promocion promocion) {
        super(envuelto);
        this.promocion = promocion;
    }

    @Override
    public BigDecimal calcular() {
        BigDecimal factor = BigDecimal.ONE.subtract(
                promocion.getPorcentajeDescuento().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        return envuelto.calcular().multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String descripcion() {
        return envuelto.descripcion() + " + descuento " + promocion.getCodigo();
    }
}
