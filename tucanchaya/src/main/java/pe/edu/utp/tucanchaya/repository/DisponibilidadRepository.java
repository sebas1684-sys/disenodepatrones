package pe.edu.utp.tucanchaya.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.tucanchaya.model.Disponibilidad;

/**
 * Repositorio Spring Data JPA de {@link pe.edu.utp.tucanchaya.model.Disponibilidad}.
 */
@Repository
public interface DisponibilidadRepository extends JpaRepository<Disponibilidad, Long> {

    List<Disponibilidad> findByCanchaIdAndFechaOrderByHoraInicio(Long canchaId, LocalDate fecha);

    boolean existsByCanchaIdAndFechaAndHoraInicio(Long canchaId, LocalDate fecha, LocalTime horaInicio);
}
