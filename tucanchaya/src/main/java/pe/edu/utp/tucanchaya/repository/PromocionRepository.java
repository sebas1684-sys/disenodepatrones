package pe.edu.utp.tucanchaya.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.tucanchaya.model.Promocion;

/**
 * Repositorio Spring Data JPA de {@link pe.edu.utp.tucanchaya.model.Promocion}.
 */
@Repository
public interface PromocionRepository extends JpaRepository<Promocion, Long> {

    Optional<Promocion> findByCodigoIgnoreCase(String codigo);
}
