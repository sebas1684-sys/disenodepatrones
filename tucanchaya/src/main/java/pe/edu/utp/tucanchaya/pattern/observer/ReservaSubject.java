package pe.edu.utp.tucanchaya.pattern.observer;

import pe.edu.utp.tucanchaya.model.Reserva;

/**
 * Sujeto observable: administra los observadores y les avisa de cada evento.
 */
public interface ReservaSubject {

    void registrar(ReservaObserver observador);

    void quitar(ReservaObserver observador);

    void notificar(Reserva reserva, EventoReserva evento);
}
