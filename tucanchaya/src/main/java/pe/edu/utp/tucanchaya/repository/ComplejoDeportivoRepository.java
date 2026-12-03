package pe.edu.utp.tucanchaya.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.tucanchaya.model.ComplejoDeportivo;

/**
 * Repositorio Spring Data JPA de {@link pe.edu.utp.tucanchaya.model.ComplejoDeportivo}.
 */
@Repository
public interface ComplejoDeportivoRepository extends JpaRepository<ComplejoDeportivo, Long> {
}
