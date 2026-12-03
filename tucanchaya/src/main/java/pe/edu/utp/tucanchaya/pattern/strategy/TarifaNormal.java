package pe.edu.utp.tucanchaya.pattern.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import pe.edu.utp.tucanchaya.model.Cancha;
import pe.edu.utp.tucanchaya.model.Disponibilidad;

/**
 * Tarifa base: se cobra el precio por hora configurado en la cancha.
 */
public class TarifaNormal implements EstrategiaTarifa {

    @Override
    public boolean aplica(Disponibilidad bloque) {
        return true;
    }

    @Override
    public BigDecimal precioPorHora(Cancha cancha, Disponibilidad bloque) {
        return cancha.getPrecioPorHora().setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String nombre() {
        return "Tarifa normal";
    }
}
