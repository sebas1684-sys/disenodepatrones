package pe.edu.utp.tucanchaya.service.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.tucanchaya.exception.RecursoNoEncontradoException;
import pe.edu.utp.tucanchaya.model.Cancha;
import pe.edu.utp.tucanchaya.model.Disponibilidad;
import pe.edu.utp.tucanchaya.model.HorarioAtencion;
import pe.edu.utp.tucanchaya.model.enums.EstadoDisponibilidad;
import pe.edu.utp.tucanchaya.repository.CanchaRepository;
import pe.edu.utp.tucanchaya.repository.DisponibilidadRepository;
import pe.edu.utp.tucanchaya.repository.HorarioAtencionRepository;
import pe.edu.utp.tucanchaya.service.DisponibilidadService;

/**
 * Implementación de {@link pe.edu.utp.tucanchaya.service.DisponibilidadService}: genera y consulta bloques horarios y cambia su estado.
 */
@Service
public class DisponibilidadServiceImpl implements DisponibilidadService {

    private final DisponibilidadRepository disponibilidadRepository;
    private final HorarioAtencionRepository horarioRepository;
    private final CanchaRepository canchaRepository;

    public DisponibilidadServiceImpl(DisponibilidadRepository disponibilidadRepository,
                                     HorarioAtencionRepository horarioRepository,
                                     CanchaRepository canchaRepository) {
        this.disponibilidadRepository = disponibilidadRepository;
        this.horarioRepository = horarioRepository;
        this.canchaRepository = canchaRepository;
    }

    @Override
    @Transactional
    public List<Disponibilidad> generarDisponibilidad(Long canchaId, LocalDate fecha) {
        Cancha cancha = canchaRepository.findById(canchaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cancha no encontrada: " + canchaId));

        List<HorarioAtencion> horarios = horarioRepository
                .findByCanchaIdAndDiaSemanaAndActivoTrue(canchaId, fecha.getDayOfWeek());

        for (HorarioAtencion horario : horarios) {
            LocalTime inicio = horario.getHoraApertura();
            while (hayEspacioParaUnBloque(inicio, horario.getHoraCierre())) {
                if (!disponibilidadRepository.existsByCanchaIdAndFechaAndHoraInicio(canchaId, fecha, inicio)) {
                    Disponibilidad bloque = new Disponibilidad(fecha, inicio, inicio.plusHours(1),
                            EstadoDisponibilidad.DISPONIBLE);
                    bloque.setCancha(cancha);
                    disponibilidadRepository.save(bloque);
                }
                inicio = inicio.plusHours(1);
            }
        }
        return disponibilidadRepository.findByCanchaIdAndFechaOrderByHoraInicio(canchaId, fecha);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Disponibilidad> listar(Long canchaId, LocalDate fecha) {
        if (!canchaRepository.existsById(canchaId)) {
            throw new RecursoNoEncontradoException("Cancha no encontrada: " + canchaId);
        }
        return disponibilidadRepository.findByCanchaIdAndFechaOrderByHoraInicio(canchaId, fecha);
    }

    @Override
    @Transactional
    public void actualizarEstado(Long id, EstadoDisponibilidad nuevoEstado) {
        Disponibilidad bloque = disponibilidadRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Disponibilidad no encontrada: " + id));
        bloque.setEstado(nuevoEstado);
        disponibilidadRepository.save(bloque);
    }

    /** Evita bucles infinitos cuando el cierre es cercano a medianoche. */
    private boolean hayEspacioParaUnBloque(LocalTime inicio, LocalTime cierre) {
        LocalTime fin = inicio.plusHours(1);
        return fin.isAfter(inicio) && !fin.isAfter(cierre);
    }
}
