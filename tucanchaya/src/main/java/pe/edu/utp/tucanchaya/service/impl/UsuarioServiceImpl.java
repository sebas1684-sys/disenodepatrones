package pe.edu.utp.tucanchaya.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.tucanchaya.dto.LoginRequest;
import pe.edu.utp.tucanchaya.dto.RegistroUsuarioRequest;
import pe.edu.utp.tucanchaya.exception.RecursoNoEncontradoException;
import pe.edu.utp.tucanchaya.exception.ReglaNegocioException;
import pe.edu.utp.tucanchaya.model.Rol;
import pe.edu.utp.tucanchaya.model.Usuario;
import pe.edu.utp.tucanchaya.repository.RolRepository;
import pe.edu.utp.tucanchaya.repository.UsuarioRepository;
import pe.edu.utp.tucanchaya.service.UsuarioService;

/**
 * Implementación de {@link pe.edu.utp.tucanchaya.service.UsuarioService}: registro y autenticación con contraseña cifrada (BCrypt).
 */
@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                              PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Usuario registrar(RegistroUsuarioRequest request) {
        if (usuarioRepository.existsByCorreo(request.correo())) {
            throw new ReglaNegocioException("Ya existe un usuario con el correo " + request.correo());
        }
        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el rol CLIENTE"));

        Usuario usuario = new Usuario(request.nombres(), request.apellidos(), request.correo(),
                passwordEncoder.encode(request.contrasena()), request.telefono());
        usuario.setRol(rolCliente);
        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario autenticar(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByCorreo(request.correo())
                .orElseThrow(() -> new ReglaNegocioException("Credenciales inválidas"));
        if (!passwordEncoder.matches(request.contrasena(), usuario.getContrasena())) {
            throw new ReglaNegocioException("Credenciales inválidas");
        }
        return usuario;
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
    }
}
