package pe.edu.utp.tucanchaya.pattern.decorator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import pe.edu.utp.tucanchaya.pattern.singleton.ConfiguracionSistema;

/**
 * Decorador que suma el cargo por servicio definido en {@link ConfiguracionSistema}.
 */
public class CargoServicioDecorator extends CalculadorDecorator {

    public CargoServicioDecorator(CalculadorTotal envuelto) {
        super(envuelto);
    }

    @Override
    public BigDecimal calcular() {
        BigDecimal porcentaje = ConfiguracionSistema.getInstance().getPorcentajeCargoServicio();
        BigDecimal factor = BigDecimal.ONE.add(porcentaje.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        return envuelto.calcular().multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String descripcion() {
        return envuelto.descripcion() + " + cargo por servicio";
    }
}
