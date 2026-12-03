package pe.edu.utp.tucanchaya.pattern.factory;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Producto concreto: procesa pagos con tarjeta (simulado).
 */
public class ProcesadorTarjeta implements ProcesadorPago {

    @Override
    public String procesar(BigDecimal monto) {
        return "TAR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
