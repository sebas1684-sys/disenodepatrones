package pe.edu.utp.tucanchaya.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Datos de entrada para pagar una reserva: reserva y método de pago.
 */
public record PagoRequest(@NotNull Long reservaId, @NotNull Long metodoPagoId) {
}
