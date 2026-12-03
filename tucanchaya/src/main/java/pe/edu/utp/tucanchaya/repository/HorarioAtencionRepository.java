package pe.edu.utp.tucanchaya.repository;

import java.time.DayOfWeek;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.tucanchaya.model.HorarioAtencion;

/**
 * Repositorio Spring Data JPA de {@link pe.edu.utp.tucanchaya.model.HorarioAtencion}.
 */
@Repository
public interface HorarioAtencionRepository extends JpaRepository<HorarioAtencion, Long> {

    List<HorarioAtencion> findByCanchaIdAndDiaSemanaAndActivoTrue(Long canchaId, DayOfWeek diaSemana);
}
