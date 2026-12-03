package pe.edu.utp.tucanchaya.exception;

/**
 * Se lanza cuando un recurso solicitado (usuario, cancha, reserva, etc.) no existe.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
