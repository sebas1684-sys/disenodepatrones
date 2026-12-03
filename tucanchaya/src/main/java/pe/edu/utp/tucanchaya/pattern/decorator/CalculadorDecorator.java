package pe.edu.utp.tucanchaya.pattern.decorator;

/**
 * Decorador base: guarda el componente envuelto y delega en él.
 */
public abstract class CalculadorDecorator implements CalculadorTotal {

    protected final CalculadorTotal envuelto;

    protected CalculadorDecorator(CalculadorTotal envuelto) {
        this.envuelto = envuelto;
    }
}
