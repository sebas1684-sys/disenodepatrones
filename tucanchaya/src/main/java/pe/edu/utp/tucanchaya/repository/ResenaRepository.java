package pe.edu.utp.tucanchaya.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.tucanchaya.model.Resena;

/**
 * Repositorio Spring Data JPA de {@link pe.edu.utp.tucanchaya.model.Resena}.
 */
@Repository
public interface ResenaRepository extends JpaRepository<Resena, Long> {

    List<Resena> findByCanchaIdOrderByFechaDesc(Long canchaId);
}
