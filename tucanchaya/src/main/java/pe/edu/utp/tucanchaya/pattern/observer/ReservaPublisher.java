package pe.edu.utp.tucanchaya.pattern.observer;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import pe.edu.utp.tucanchaya.model.Reserva;

/**
 * Sujeto concreto. Spring inyecta todos los {@link ReservaObserver} existentes
 * y se registran al construirse, de modo que agregar un observador nuevo no
 * requiere tocar esta clase ni el servicio de reservas.
 */
@Component
public class ReservaPublisher implements ReservaSubject {

    private final List<ReservaObserver> observadores = new ArrayList<>();

    public ReservaPublisher(List<ReservaObserver> disponibles) {
        disponibles.forEach(this::registrar);
    }

    @Override
    public void registrar(ReservaObserver observador) {
        observadores.add(observador);
    }

    @Override
    public void quitar(ReservaObserver observador) {
        observadores.remove(observador);
    }

    @Override
    public void notificar(Reserva reserva, EventoReserva evento) {
        observadores.forEach(o -> o.actualizar(reserva, evento));
    }
}
