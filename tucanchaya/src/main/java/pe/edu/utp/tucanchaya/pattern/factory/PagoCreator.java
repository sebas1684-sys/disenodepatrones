package pe.edu.utp.tucanchaya.pattern.factory;

import java.time.LocalDateTime;
import pe.edu.utp.tucanchaya.model.MetodoPago;
import pe.edu.utp.tucanchaya.model.Pago;
import pe.edu.utp.tucanchaya.model.Reserva;
import pe.edu.utp.tucanchaya.model.enums.EstadoPago;

/**
 * Patrón Factory Method (creacional): creador abstracto.
 * <p>
 * Problema: cada método de pago se procesa distinto, pero el registro del {@link Pago}
 * es siempre el mismo flujo.
 * <p>
 * Solución: {@link #registrarPago} define el flujo común y delega en las subclases
 * la creación del {@link ProcesadorPago} concreto ({@link #crearProcesador()}).
 */
public abstract class PagoCreator {

    /**
     * Factory Method: cada creador concreto decide qué procesador instanciar.
     *
     * @return procesador de pago del medio correspondiente
     */
    protected abstract ProcesadorPago crearProcesador();

    /**
     * Procesa el cobro de la reserva y construye el registro de pago.
     *
     * @param reserva reserva a pagar
     * @param metodo  método de pago elegido
     * @return pago completado, listo para guardar
     */
    public final Pago registrarPago(Reserva reserva, MetodoPago metodo) {
        ProcesadorPago procesador = crearProcesador();
        String referencia = procesador.procesar(reserva.getTotal());

        Pago pago = new Pago(reserva.getTotal(), LocalDateTime.now(), EstadoPago.COMPLETADO, referencia);
        pago.setReserva(reserva);
        pago.setMetodoPago(metodo);
        return pago;
    }
}
