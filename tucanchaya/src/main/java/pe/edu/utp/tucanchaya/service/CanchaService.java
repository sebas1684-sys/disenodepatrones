package pe.edu.utp.tucanchaya.service;

import java.util.List;
import pe.edu.utp.tucanchaya.model.Cancha;
import pe.edu.utp.tucanchaya.model.ComplejoDeportivo;

/**
 * Consulta de complejos deportivos y sus canchas.
 */
public interface CanchaService {

    List<ComplejoDeportivo> listarComplejos();

    /**
     * Lista las canchas, opcionalmente filtradas por complejo.
     *
     * @param complejoId id del complejo, o {@code null} para listar todas
     * @return canchas encontradas
     */
    List<Cancha> listarCanchas(Long complejoId);

    /**
     * @param id identificador de la cancha
     * @return cancha encontrada
     * @throws pe.edu.utp.tucanchaya.exception.RecursoNoEncontradoException si no existe
     */
    Cancha buscarPorId(Long id);
}
