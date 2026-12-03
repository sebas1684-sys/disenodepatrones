package pe.edu.utp.tucanchaya.pattern.observer;

import org.springframework.stereotype.Component;
import pe.edu.utp.tucanchaya.model.DetalleReserva;
import pe.edu.utp.tucanchaya.model.Reserva;
import pe.edu.utp.tucanchaya.model.enums.EstadoDisponibilidad;
import pe.edu.utp.tucanchaya.service.DisponibilidadService;

/**
 * Observador que bloquea los horarios al crear una reserva y los libera si se cancela.
 */
@Component
public class DisponibilidadObserver implements ReservaObserver {

    private final DisponibilidadService disponibilidadService;

    public DisponibilidadObserver(DisponibilidadService disponibilidadService) {
        this.disponibilidadService = disponibilidadService;
    }

    @Override
    public void actualizar(Reserva reserva, EventoReserva evento) {
        EstadoDisponibilidad nuevoEstado;
        if (evento == EventoReserva.CREADA) {
            nuevoEstado = EstadoDisponibilidad.RESERVADA;
        } else if (evento == EventoReserva.CANCELADA) {
            nuevoEstado = EstadoDisponibilidad.DISPONIBLE;
        } else {
            return;
        }
        for (DetalleReserva detalle : reserva.getDetalles()) {
            disponibilidadService.actualizarEstado(detalle.getDisponibilidad().getId(), nuevoEstado);
        }
    }
}
