package pe.edu.utp.tucanchaya.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.utp.tucanchaya.model.Calificacion;

/**
 * Repositorio Spring Data JPA de {@link pe.edu.utp.tucanchaya.model.Calificacion}.
 */
@Repository
public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {

    @Query("select avg(c.puntuacion) from Calificacion c where c.cancha.id = :canchaId")
    Double promedioPorCancha(@Param("canchaId") Long canchaId);
}
