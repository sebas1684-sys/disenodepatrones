package pe.edu.utp.tucanchaya.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.tucanchaya.model.MetodoPago;

/**
 * Repositorio Spring Data JPA de {@link pe.edu.utp.tucanchaya.model.MetodoPago}.
 */
@Repository
public interface MetodoPagoRepository extends JpaRepository<MetodoPago, Long> {

    List<MetodoPago> findByActivoTrue();
}
