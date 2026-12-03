package pe.edu.utp.tucanchaya.pattern.factory;

import java.math.BigDecimal;

/**
 * Producto del patrón Factory Method: procesa un pago según el medio elegido.
 * Los pagos son simulados; no hay integración con pasarelas reales.
 */
public interface ProcesadorPago {

    /**
     * Procesa el cobro y devuelve la referencia de la operación.
     *
     * @param monto importe a cobrar
     * @return referencia generada para el pago
     */
    String procesar(BigDecimal monto);
}
