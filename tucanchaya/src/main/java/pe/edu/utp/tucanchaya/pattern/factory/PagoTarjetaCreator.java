package pe.edu.utp.tucanchaya.pattern.factory;

/**
 * Creador concreto (Factory Method) que instancia el {@link ProcesadorTarjeta}.
 */
public class PagoTarjetaCreator extends PagoCreator {

    @Override
    protected ProcesadorPago crearProcesador() {
        return new ProcesadorTarjeta();
    }
}
