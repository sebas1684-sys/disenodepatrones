package pe.edu.utp.tucanchaya.pattern.observer;

import org.springframework.stereotype.Component;
import pe.edu.utp.tucanchaya.model.Reserva;
import pe.edu.utp.tucanchaya.model.enums.TipoNotificacion;
import pe.edu.utp.tucanchaya.service.NotificacionService;

/**
 * Observador que registra una notificación interna para el usuario de la reserva.
 */
@Component
public class NotificacionObserver implements ReservaObserver {

    private final NotificacionService notificacionService;

    public NotificacionObserver(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @Override
    public void actualizar(Reserva reserva, EventoReserva evento) {
        TipoNotificacion tipo = switch (evento) {
            case CREADA -> TipoNotificacion.RESERVA_CREADA;
            case CONFIRMADA -> TipoNotificacion.RESERVA_CONFIRMADA;
            case CANCELADA -> TipoNotificacion.RESERVA_CANCELADA;
        };
        String mensaje = switch (evento) {
            case CREADA -> "Tu reserva " + reserva.getCodigo() + " fue registrada y está pendiente de pago.";
            case CONFIRMADA -> "Tu reserva " + reserva.getCodigo() + " fue confirmada. ¡Te esperamos en la cancha!";
            case CANCELADA -> "Tu reserva " + reserva.getCodigo() + " fue cancelada.";
        };
        notificacionService.crear(reserva.getUsuario(), tipo, mensaje);
    }
}
