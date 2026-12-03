package pe.edu.utp.tucanchaya.pattern.strategy;

import java.math.BigDecimal;
import pe.edu.utp.tucanchaya.model.Cancha;
import pe.edu.utp.tucanchaya.model.Disponibilidad;

/**
 * Patrón Strategy (comportamiento): contrato común de las tarifas.
 * <p>
 * Cada implementación encapsula una forma distinta de calcular el precio por hora
 * de un bloque. Agregar una tarifa nueva no obliga a modificar el resto del sistema
 * (principio abierto/cerrado).
 */
public interface EstrategiaTarifa {

    /**
     * Indica si esta tarifa corresponde al bloque horario indicado.
     *
     * @param bloque franja horaria a evaluar
     * @return {@code true} si la estrategia debe usarse para ese bloque
     */
    boolean aplica(Disponibilidad bloque);

    /**
     * Calcula el precio por hora de la cancha para el bloque.
     *
     * @param cancha cancha reservada
     * @param bloque franja horaria
     * @return precio por hora con la tarifa aplicada
     */
    BigDecimal precioPorHora(Cancha cancha, Disponibilidad bloque);

    /**
     * @return nombre legible de la tarifa
     */
    String nombre();
}
