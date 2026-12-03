package pe.edu.utp.tucanchaya.service;

import java.util.List;
import pe.edu.utp.tucanchaya.model.Notificacion;
import pe.edu.utp.tucanchaya.model.Usuario;
import pe.edu.utp.tucanchaya.model.enums.TipoNotificacion;

/**
 * Notificaciones internas del sistema (sin SMS ni correo externo).
 */
public interface NotificacionService {

    Notificacion crear(Usuario usuario, TipoNotificacion tipo, String mensaje);

    List<Notificacion> listarPorUsuario(Long usuarioId);

    /**
     * Marca una notificación como leída.
     *
     * @param id notificación a actualizar
     * @return notificación actualizada
     */
    Notificacion marcarLeida(Long id);
}
