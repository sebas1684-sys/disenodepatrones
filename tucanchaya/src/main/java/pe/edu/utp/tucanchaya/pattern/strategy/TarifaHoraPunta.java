package pe.edu.utp.tucanchaya.pattern.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import pe.edu.utp.tucanchaya.model.Cancha;
import pe.edu.utp.tucanchaya.model.Disponibilidad;
import pe.edu.utp.tucanchaya.pattern.singleton.ConfiguracionSistema;

/**
 * Tarifa de hora punta: recargo del 25 % para los bloques que inician dentro de la
 * franja definida en {@link ConfiguracionSistema}.
 */
public class TarifaHoraPunta implements EstrategiaTarifa {

    private static final BigDecimal FACTOR = new BigDecimal("1.25");

    @Override
    public boolean aplica(Disponibilidad bloque) {
        ConfiguracionSistema config = ConfiguracionSistema.getInstance();
        LocalTime inicio = bloque.getHoraInicio();
        return !inicio.isBefore(config.getInicioHoraPunta()) && inicio.isBefore(config.getFinHoraPunta());
    }

    @Override
    public BigDecimal precioPorHora(Cancha cancha, Disponibilidad bloque) {
        return cancha.getPrecioPorHora().multiply(FACTOR).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String nombre() {
        return "Tarifa hora punta";
    }
}
