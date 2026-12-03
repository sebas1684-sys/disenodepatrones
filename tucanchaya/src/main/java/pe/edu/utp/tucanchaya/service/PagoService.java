package pe.edu.utp.tucanchaya.service;

import java.util.List;
import pe.edu.utp.tucanchaya.dto.PagoRequest;
import pe.edu.utp.tucanchaya.model.MetodoPago;
import pe.edu.utp.tucanchaya.model.Pago;

/**
 * Registro (simulado) de pagos de reservas.
 */
public interface PagoService {

    /**
     * Registra el pago de una reserva pendiente y la confirma.
     *
     * @param request reserva y método de pago elegido
     * @return pago registrado
     * @throws pe.edu.utp.tucanchaya.exception.ReglaNegocioException si la reserva no está pendiente o ya fue pagada
     */
    Pago pagar(PagoRequest request);

    List<MetodoPago> listarMetodosActivos();
}
