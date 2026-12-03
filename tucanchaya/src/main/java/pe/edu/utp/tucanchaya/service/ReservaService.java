package pe.edu.utp.tucanchaya.service;

import java.util.List;
import pe.edu.utp.tucanchaya.dto.CrearReservaRequest;
import pe.edu.utp.tucanchaya.model.Reserva;

/**
 * Casos de uso del ciclo de vida de una reserva: crear, consultar, confirmar y cancelar.
 */
public interface ReservaService {

    /**
     * Crea una reserva PENDIENTE. Valida que cada bloque exista, esté disponible,
     * no haya pasado y que la cancha esté activa. Aplica la promoción si se envió un código.
     *
     * @param request usuario, bloques y código promocional opcional
     * @return reserva registrada con su total calculado
     * @throws pe.edu.utp.tucanchaya.exception.ReglaNegocioException si algún horario no está disponible
     */
    Reserva crear(CrearReservaRequest request);

    Reserva buscarPorId(Long id);

    List<Reserva> listarPorUsuario(Long usuarioId);

    /**
     * Confirma una reserva pendiente (se invoca al registrarse el pago).
     *
     * @param id reserva a confirmar
     * @return reserva confirmada
     */
    Reserva confirmar(Long id);

    /**
     * Cancela una reserva respetando la anticipación mínima configurada. Libera los
     * horarios y marca el pago como reembolsado si existía.
     *
     * @param id reserva a cancelar
     * @return reserva cancelada
     * @throws pe.edu.utp.tucanchaya.exception.ReglaNegocioException si ya está cancelada o fuera de plazo
     */
    Reserva cancelar(Long id);
}
