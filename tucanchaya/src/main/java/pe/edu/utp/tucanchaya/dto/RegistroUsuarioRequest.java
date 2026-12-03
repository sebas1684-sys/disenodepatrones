package pe.edu.utp.tucanchaya.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada para registrar un usuario nuevo.
 */
public record RegistroUsuarioRequest(
        @NotBlank String nombres,
        @NotBlank String apellidos,
        @NotBlank @Email String correo,
        @NotBlank @Size(min = 6, message = "debe tener al menos 6 caracteres") String contrasena,
        String telefono) {
}
