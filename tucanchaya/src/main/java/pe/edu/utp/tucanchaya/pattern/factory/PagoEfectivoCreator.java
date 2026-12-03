package pe.edu.utp.tucanchaya.pattern.factory;

/**
 * Creador concreto (Factory Method) que instancia el {@link ProcesadorEfectivo}.
 */
public class PagoEfectivoCreator extends PagoCreator {

    @Override
    protected ProcesadorPago crearProcesador() {
        return new ProcesadorEfectivo();
    }
}
