package pe.edu.utp.tucanchaya.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Datos de entrada para crear una reserva: usuario, bloques horarios y código promocional opcional.
 */
public record CrearReservaRequest(
        @NotNull Long usuarioId,
        @NotEmpty List<Long> disponibilidadIds,
        String codigoPromocion) {
}
