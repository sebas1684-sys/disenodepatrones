package pe.edu.utp.tucanchaya.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.tucanchaya.model.Notificacion;

/**
 * Repositorio Spring Data JPA de {@link pe.edu.utp.tucanchaya.model.Notificacion}.
 */
@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    List<Notificacion> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
}
