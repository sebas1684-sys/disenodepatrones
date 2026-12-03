package pe.edu.utp.tucanchaya.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.tucanchaya.model.DetalleReserva;

/**
 * Repositorio Spring Data JPA de {@link pe.edu.utp.tucanchaya.model.DetalleReserva}.
 */
@Repository
public interface DetalleReservaRepository extends JpaRepository<DetalleReserva, Long> {
}
