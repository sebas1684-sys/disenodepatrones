package pe.edu.utp.tucanchaya.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.tucanchaya.model.Cancha;

/**
 * Repositorio Spring Data JPA de {@link pe.edu.utp.tucanchaya.model.Cancha}.
 */
@Repository
public interface CanchaRepository extends JpaRepository<Cancha, Long> {

    List<Cancha> findByComplejoId(Long complejoId);
}
