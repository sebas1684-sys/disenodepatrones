package pe.edu.utp.tucanchaya.service;

import pe.edu.utp.tucanchaya.model.Promocion;

/**
 * Validación de códigos promocionales.
 */
public interface PromocionService {

    /**
     * Busca la promoción por código y verifica que esté vigente hoy.
     *
     * @param codigo código ingresado por el usuario
     * @return promoción vigente
     * @throws pe.edu.utp.tucanchaya.exception.RecursoNoEncontradoException si el código no existe
     * @throws pe.edu.utp.tucanchaya.exception.ReglaNegocioException si está fuera de vigencia
     */
    Promocion validarVigente(String codigo);
}
