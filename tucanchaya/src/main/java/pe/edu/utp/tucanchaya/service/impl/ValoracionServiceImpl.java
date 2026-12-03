package pe.edu.utp.tucanchaya.service.impl;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.tucanchaya.dto.ValoracionRequest;
import pe.edu.utp.tucanchaya.model.Calificacion;
import pe.edu.utp.tucanchaya.model.Cancha;
import pe.edu.utp.tucanchaya.model.Resena;
import pe.edu.utp.tucanchaya.model.Usuario;
import pe.edu.utp.tucanchaya.repository.CalificacionRepository;
import pe.edu.utp.tucanchaya.repository.ResenaRepository;
import pe.edu.utp.tucanchaya.service.CanchaService;
import pe.edu.utp.tucanchaya.service.UsuarioService;
import pe.edu.utp.tucanchaya.service.ValoracionService;

/**
 * Implementación de {@link pe.edu.utp.tucanchaya.service.ValoracionService}: registra calificaciones y reseñas y calcula el promedio.
 */
@Service
public class ValoracionServiceImpl implements ValoracionService {

    private final CalificacionRepository calificacionRepository;
    private final ResenaRepository resenaRepository;
    private final UsuarioService usuarioService;
    private final CanchaService canchaService;

    public ValoracionServiceImpl(CalificacionRepository calificacionRepository, ResenaRepository resenaRepository,
                                 UsuarioService usuarioService, CanchaService canchaService) {
        this.calificacionRepository = calificacionRepository;
        this.resenaRepository = resenaRepository;
        this.usuarioService = usuarioService;
        this.canchaService = canchaService;
    }

    @Override
    @Transactional
    public Calificacion valorar(ValoracionRequest request) {
        Usuario usuario = usuarioService.buscarPorId(request.usuarioId());
        Cancha cancha = canchaService.buscarPorId(request.canchaId());
        LocalDate hoy = LocalDate.now();

        Calificacion calificacion = new Calificacion(request.puntuacion(), hoy);
        calificacion.setUsuario(usuario);
        calificacion.setCancha(cancha);
        calificacion = calificacionRepository.save(calificacion);

        if (request.comentario() != null && !request.comentario().isBlank()) {
            Resena resena = new Resena(request.comentario().trim(), hoy);
            resena.setUsuario(usuario);
            resena.setCancha(cancha);
            resenaRepository.save(resena);
        }
        return calificacion;
    }

    @Override
    @Transactional(readOnly = true)
    public double promedio(Long canchaId) {
        Double promedio = calificacionRepository.promedioPorCancha(canchaId);
        return promedio == null ? 0.0 : promedio;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Resena> listarResenas(Long canchaId) {
        return resenaRepository.findByCanchaIdOrderByFechaDesc(canchaId);
    }
}
