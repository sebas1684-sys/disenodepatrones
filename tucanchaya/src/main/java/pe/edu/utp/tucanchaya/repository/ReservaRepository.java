package pe.edu.utp.tucanchaya.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.tucanchaya.model.Reserva;

/**
 * Repositorio Spring Data JPA de {@link pe.edu.utp.tucanchaya.model.Reserva}.
 */
@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);
}
