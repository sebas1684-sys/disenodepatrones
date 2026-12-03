package pe.edu.utp.tucanchaya.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.tucanchaya.exception.RecursoNoEncontradoException;
import pe.edu.utp.tucanchaya.model.Cancha;
import pe.edu.utp.tucanchaya.model.ComplejoDeportivo;
import pe.edu.utp.tucanchaya.repository.CanchaRepository;
import pe.edu.utp.tucanchaya.repository.ComplejoDeportivoRepository;
import pe.edu.utp.tucanchaya.service.CanchaService;

/**
 * Implementación de {@link pe.edu.utp.tucanchaya.service.CanchaService}: consulta de complejos y canchas.
 */
@Service
@Transactional(readOnly = true)
public class CanchaServiceImpl implements CanchaService {

    private final CanchaRepository canchaRepository;
    private final ComplejoDeportivoRepository complejoRepository;

    public CanchaServiceImpl(CanchaRepository canchaRepository, ComplejoDeportivoRepository complejoRepository) {
        this.canchaRepository = canchaRepository;
        this.complejoRepository = complejoRepository;
    }

    @Override
    public List<ComplejoDeportivo> listarComplejos() {
        return complejoRepository.findAll();
    }

    @Override
    public List<Cancha> listarCanchas(Long complejoId) {
        return complejoId == null ? canchaRepository.findAll() : canchaRepository.findByComplejoId(complejoId);
    }

    @Override
    public Cancha buscarPorId(Long id) {
        return canchaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cancha no encontrada: " + id));
    }
}
