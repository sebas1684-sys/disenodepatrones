package pe.edu.utp.tucanchaya.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.tucanchaya.model.Rol;

/**
 * Repositorio Spring Data JPA de {@link pe.edu.utp.tucanchaya.model.Rol}.
 */
@Repository
public interface RolRepository extends JpaRepository<Rol, Long> {

    Optional<Rol> findByNombre(String nombre);
}
