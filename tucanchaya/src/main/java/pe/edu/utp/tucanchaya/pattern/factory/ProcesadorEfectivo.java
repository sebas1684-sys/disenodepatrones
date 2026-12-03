package pe.edu.utp.tucanchaya.pattern.factory;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Producto concreto: procesa pagos en efectivo (simulado).
 */
public class ProcesadorEfectivo implements ProcesadorPago {

    @Override
    public String procesar(BigDecimal monto) {
        return "EFE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
