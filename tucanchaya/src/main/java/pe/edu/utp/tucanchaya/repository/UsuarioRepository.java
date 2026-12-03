package pe.edu.utp.tucanchaya.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.tucanchaya.model.Usuario;

/**
 * Repositorio Spring Data JPA de {@link pe.edu.utp.tucanchaya.model.Usuario}.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);
}
