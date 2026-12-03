package pe.edu.utp.tucanchaya.service;

import java.util.List;
import pe.edu.utp.tucanchaya.dto.ValoracionRequest;
import pe.edu.utp.tucanchaya.model.Calificacion;
import pe.edu.utp.tucanchaya.model.Resena;

/**
 * Calificaciones y reseñas de las canchas.
 */
public interface ValoracionService {

    /**
     * Registra la calificación y, si viene comentario, también la reseña.
     *
     * @param request usuario, cancha, puntuación (1 a 5) y comentario opcional
     * @return calificación registrada
     */
    Calificacion valorar(ValoracionRequest request);

    /**
     * @param canchaId cancha consultada
     * @return promedio de puntuaciones, o 0.0 si aún no tiene calificaciones
     */
    double promedio(Long canchaId);

    List<Resena> listarResenas(Long canchaId);
}
