package pe.edu.utp.tucanchaya.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.tucanchaya.model.Deporte;

/**
 * Repositorio Spring Data JPA de {@link pe.edu.utp.tucanchaya.model.Deporte}.
 */
@Repository
public interface DeporteRepository extends JpaRepository<Deporte, Long> {
}
