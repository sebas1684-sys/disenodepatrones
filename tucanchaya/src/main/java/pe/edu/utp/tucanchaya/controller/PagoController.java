package pe.edu.utp.tucanchaya.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.tucanchaya.dto.PagoRequest;
import pe.edu.utp.tucanchaya.model.MetodoPago;
import pe.edu.utp.tucanchaya.model.Pago;
import pe.edu.utp.tucanchaya.service.PagoService;

/**
 * API REST de pagos y métodos de pago activos.
 */
@RestController
@RequestMapping("/api")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @GetMapping("/metodos-pago")
    public List<MetodoPago> metodos() {
        return pagoService.listarMetodosActivos();
    }

    @PostMapping("/pagos")
    @ResponseStatus(HttpStatus.CREATED)
    public Pago pagar(@Valid @RequestBody PagoRequest request) {
        return pagoService.pagar(request);
    }
}
