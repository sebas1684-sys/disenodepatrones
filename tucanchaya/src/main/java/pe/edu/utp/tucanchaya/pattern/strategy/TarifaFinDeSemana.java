package pe.edu.utp.tucanchaya.pattern.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import pe.edu.utp.tucanchaya.model.Cancha;
import pe.edu.utp.tucanchaya.model.Disponibilidad;

/**
 * Tarifa de fin de semana: recargo del 15 % los sábados y domingos.
 */
public class TarifaFinDeSemana implements EstrategiaTarifa {

    private static final BigDecimal FACTOR = new BigDecimal("1.15");

    @Override
    public boolean aplica(Disponibilidad bloque) {
        DayOfWeek dia = bloque.getFecha().getDayOfWeek();
        return dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY;
    }

    @Override
    public BigDecimal precioPorHora(Cancha cancha, Disponibilidad bloque) {
        return cancha.getPrecioPorHora().multiply(FACTOR).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String nombre() {
        return "Tarifa fin de semana";
    }
}
