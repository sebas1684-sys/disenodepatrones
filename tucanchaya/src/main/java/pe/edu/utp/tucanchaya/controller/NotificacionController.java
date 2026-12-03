package pe.edu.utp.tucanchaya.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.tucanchaya.model.Notificacion;
import pe.edu.utp.tucanchaya.service.NotificacionService;

/**
 * API REST de consulta y lectura de notificaciones del usuario.
 */
@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionService notificacionService;

    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<Notificacion> porUsuario(@PathVariable Long usuarioId) {
        return notificacionService.listarPorUsuario(usuarioId);
    }

    @PutMapping("/{id}/leida")
    public Notificacion marcarLeida(@PathVariable Long id) {
        return notificacionService.marcarLeida(id);
    }
}
