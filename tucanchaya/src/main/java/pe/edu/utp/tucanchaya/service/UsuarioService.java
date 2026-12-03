package pe.edu.utp.tucanchaya.service;

import pe.edu.utp.tucanchaya.dto.LoginRequest;
import pe.edu.utp.tucanchaya.dto.RegistroUsuarioRequest;
import pe.edu.utp.tucanchaya.model.Usuario;

/**
 * Casos de uso de registro e inicio de sesión de usuarios.
 */
public interface UsuarioService {

    /**
     * Registra un nuevo usuario con rol CLIENTE y contraseña cifrada.
     *
     * @param request datos del registro
     * @return usuario creado
     * @throws pe.edu.utp.tucanchaya.exception.ReglaNegocioException si el correo ya existe
     */
    Usuario registrar(RegistroUsuarioRequest request);

    /**
     * Valida las credenciales del usuario.
     *
     * @param request correo y contraseña
     * @return usuario autenticado
     * @throws pe.edu.utp.tucanchaya.exception.ReglaNegocioException si las credenciales no coinciden
     */
    Usuario autenticar(LoginRequest request);

    /**
     * @param id identificador del usuario
     * @return usuario encontrado
     * @throws pe.edu.utp.tucanchaya.exception.RecursoNoEncontradoException si no existe
     */
    Usuario buscarPorId(Long id);
}
