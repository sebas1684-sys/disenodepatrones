package pe.edu.utp.tucanchaya.service.impl;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.tucanchaya.exception.RecursoNoEncontradoException;
import pe.edu.utp.tucanchaya.exception.ReglaNegocioException;
import pe.edu.utp.tucanchaya.model.Promocion;
import pe.edu.utp.tucanchaya.repository.PromocionRepository;
import pe.edu.utp.tucanchaya.service.PromocionService;

/**
 * Implementación de {@link pe.edu.utp.tucanchaya.service.PromocionService}: valida códigos promocionales vigentes.
 */
@Service
@Transactional(readOnly = true)
public class PromocionServiceImpl implements PromocionService {

    private final PromocionRepository promocionRepository;

    public PromocionServiceImpl(PromocionRepository promocionRepository) {
        this.promocionRepository = promocionRepository;
    }

    @Override
    public Promocion validarVigente(String codigo) {
        Promocion promocion = promocionRepository.findByCodigoIgnoreCase(codigo.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("Promoción no encontrada: " + codigo));
        LocalDate hoy = LocalDate.now();
        if (hoy.isBefore(promocion.getFechaInicio()) || hoy.isAfter(promocion.getFechaFin())) {
            throw new ReglaNegocioException("La promoción " + promocion.getCodigo() + " no está vigente");
        }
        return promocion;
    }
}
