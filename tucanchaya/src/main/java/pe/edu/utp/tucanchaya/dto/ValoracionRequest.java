package pe.edu.utp.tucanchaya.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Datos de entrada para calificar y reseñar una cancha.
 */
public record ValoracionRequest(
        @NotNull Long usuarioId,
        @NotNull Long canchaId,
        @NotNull @Min(1) @Max(5) Integer puntuacion,
        String comentario) {
}
