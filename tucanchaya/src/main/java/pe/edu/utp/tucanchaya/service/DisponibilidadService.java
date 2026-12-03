package pe.edu.utp.tucanchaya.service;

import java.time.LocalDate;
import java.util.List;
import pe.edu.utp.tucanchaya.model.Disponibilidad;
import pe.edu.utp.tucanchaya.model.enums.EstadoDisponibilidad;

/**
 * Administración de los bloques horarios reservables de cada cancha.
 */
public interface DisponibilidadService {

    /**
     * Genera bloques de una hora para la fecha, según los horarios de atención activos
     * de la cancha. Los bloques que ya existen no se duplican.
     *
     * @param canchaId cancha para la que se generan los bloques
     * @param fecha    día a generar
     * @return todos los bloques de ese día, ordenados por hora
     */
    List<Disponibilidad> generarDisponibilidad(Long canchaId, LocalDate fecha);

    /**
     * @param canchaId cancha consultada
     * @param fecha    día consultado
     * @return bloques del día ordenados por hora de inicio
     */
    List<Disponibilidad> listar(Long canchaId, LocalDate fecha);

    /**
     * Cambia el estado de un bloque (DISPONIBLE o RESERVADA).
     *
     * @param id          bloque a actualizar
     * @param nuevoEstado estado destino
     */
    void actualizarEstado(Long id, EstadoDisponibilidad nuevoEstado);
}
