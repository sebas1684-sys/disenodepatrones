package pe.edu.utp.tucanchaya.pattern.factory;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Producto concreto: procesa pagos por transferencia (simulado).
 */
public class ProcesadorTransferencia implements ProcesadorPago {

    @Override
    public String procesar(BigDecimal monto) {
        return "TRF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
