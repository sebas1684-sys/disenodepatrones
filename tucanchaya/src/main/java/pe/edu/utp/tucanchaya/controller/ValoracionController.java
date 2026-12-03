package pe.edu.utp.tucanchaya.controller;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.tucanchaya.dto.ValoracionRequest;
import pe.edu.utp.tucanchaya.model.Calificacion;
import pe.edu.utp.tucanchaya.model.Resena;
import pe.edu.utp.tucanchaya.service.ValoracionService;

/**
 * API REST de calificaciones y reseñas de canchas.
 */
@RestController
@RequestMapping("/api/valoraciones")
public class ValoracionController {

    private final ValoracionService valoracionService;

    public ValoracionController(ValoracionService valoracionService) {
        this.valoracionService = valoracionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Calificacion valorar(@Valid @RequestBody ValoracionRequest request) {
        return valoracionService.valorar(request);
    }

    @GetMapping("/cancha/{canchaId}/resenas")
    public List<Resena> resenas(@PathVariable Long canchaId) {
        return valoracionService.listarResenas(canchaId);
    }

    @GetMapping("/cancha/{canchaId}/promedio")
    public Map<String, Object> promedio(@PathVariable Long canchaId) {
        return Map.of("canchaId", canchaId, "promedio", valoracionService.promedio(canchaId));
    }
}
