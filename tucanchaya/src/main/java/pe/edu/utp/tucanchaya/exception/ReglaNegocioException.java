package pe.edu.utp.tucanchaya.exception;

/**
 * Se lanza cuando una operación incumple una regla del negocio
 * (horario ocupado, promoción vencida, cancelación fuera de plazo, etc.).
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
