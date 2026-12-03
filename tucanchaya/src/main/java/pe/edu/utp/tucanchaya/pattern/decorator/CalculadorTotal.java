package pe.edu.utp.tucanchaya.pattern.decorator;

import java.math.BigDecimal;

/**
 * Patrón Decorator (estructural): componente común.
 * <p>
 * Problema: el total de una reserva puede llevar descuentos y cargos opcionales
 * combinados de distintas formas. Con herencia habría una subclase por cada combinación.
 * <p>
 * Solución: decoradores que envuelven el cálculo y le agregan comportamiento.
 */
public interface CalculadorTotal {

    /**
     * @return monto calculado hasta este punto de la cadena
     */
    BigDecimal calcular();

    /**
     * @return descripción de los conceptos aplicados
     */
    String descripcion();
}
