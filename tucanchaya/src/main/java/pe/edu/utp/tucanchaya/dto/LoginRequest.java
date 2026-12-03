package pe.edu.utp.tucanchaya.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Credenciales de inicio de sesión (correo y contraseña).
 */
public record LoginRequest(@NotBlank String correo, @NotBlank String contrasena) {
}
