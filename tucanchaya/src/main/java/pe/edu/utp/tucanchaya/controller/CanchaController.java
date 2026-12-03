package pe.edu.utp.tucanchaya.controller;

import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.tucanchaya.model.Cancha;
import pe.edu.utp.tucanchaya.model.ComplejoDeportivo;
import pe.edu.utp.tucanchaya.model.Disponibilidad;
import pe.edu.utp.tucanchaya.service.CanchaService;
import pe.edu.utp.tucanchaya.service.DisponibilidadService;

/**
 * API REST de complejos, canchas y disponibilidad horaria.
 */
@RestController
@RequestMapping("/api")
public class CanchaController {

    private final CanchaService canchaService;
    private final DisponibilidadService disponibilidadService;

    public CanchaController(CanchaService canchaService, DisponibilidadService disponibilidadService) {
        this.canchaService = canchaService;
        this.disponibilidadService = disponibilidadService;
    }

    @GetMapping("/complejos")
    public List<ComplejoDeportivo> complejos() {
        return canchaService.listarComplejos();
    }

    @GetMapping("/canchas")
    public List<Cancha> canchas(@RequestParam(required = false) Long complejoId) {
        return canchaService.listarCanchas(complejoId);
    }

    @GetMapping("/canchas/{id}")
    public Cancha cancha(@PathVariable Long id) {
        return canchaService.buscarPorId(id);
    }

    @GetMapping("/canchas/{id}/disponibilidad")
    public List<Disponibilidad> disponibilidad(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return disponibilidadService.listar(id, fecha);
    }

    @PostMapping("/canchas/{id}/disponibilidad/generar")
    public List<Disponibilidad> generar(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return disponibilidadService.generarDisponibilidad(id, fecha);
    }
}
