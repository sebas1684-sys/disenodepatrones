package pe.edu.utp.tucanchaya.pattern.factory;

/**
 * Creador concreto (Factory Method) que instancia el {@link ProcesadorTransferencia}.
 */
public class PagoTransferenciaCreator extends PagoCreator {

    @Override
    protected ProcesadorPago crearProcesador() {
        return new ProcesadorTransferencia();
    }
}
