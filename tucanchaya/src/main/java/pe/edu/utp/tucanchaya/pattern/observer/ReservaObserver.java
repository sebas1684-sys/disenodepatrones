package pe.edu.utp.tucanchaya.pattern.observer;

import pe.edu.utp.tucanchaya.model.Reserva;

/**
 * Patrón Observer (comportamiento): observador de eventos de reserva.
 * <p>
 * Problema: al crear, confirmar o cancelar una reserva deben ocurrir varias cosas
 * (avisar al usuario, bloquear o liberar horarios) sin que el servicio de reservas
 * conozca cada detalle.
 * <p>
 * Solución: el servicio notifica al sujeto y cada observador reacciona por su cuenta.
 */
public interface ReservaObserver {

    /**
     * Reacciona a un evento ocurrido sobre una reserva.
     *
     * @param reserva reserva afectada
     * @param evento  tipo de evento
     */
    void actualizar(Reserva reserva, EventoReserva evento);
}
