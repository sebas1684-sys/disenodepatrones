package pe.edu.utp.tucanchaya.pattern.factory;

import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;
import pe.edu.utp.tucanchaya.exception.ReglaNegocioException;

/**
 * Elige el creador que corresponde al nombre del método de pago.
 */
@Component
public class PagoCreatorRegistry {

    private final Map<String, PagoCreator> creadores = Map.of(
            "EFECTIVO", new PagoEfectivoCreator(),
            "TRANSFERENCIA", new PagoTransferenciaCreator(),
            "TARJETA", new PagoTarjetaCreator());

    /**
     * @param nombreMetodo nombre del método de pago (no distingue mayúsculas)
     * @return creador asociado
     * @throws ReglaNegocioException si el método no tiene un procesador soportado
     */
    public PagoCreator obtener(String nombreMetodo) {
        PagoCreator creador = creadores.get(nombreMetodo.trim().toUpperCase(Locale.ROOT));
        if (creador == null) {
            throw new ReglaNegocioException("Método de pago no soportado: " + nombreMetodo);
        }
        return creador;
    }
}
