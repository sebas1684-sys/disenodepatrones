package pe.edu.utp.tucanchaya.pattern.builder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import pe.edu.utp.tucanchaya.model.Disponibilidad;
import pe.edu.utp.tucanchaya.model.DetalleReserva;
import pe.edu.utp.tucanchaya.model.Promocion;
import pe.edu.utp.tucanchaya.model.Reserva;
import pe.edu.utp.tucanchaya.model.Usuario;
import pe.edu.utp.tucanchaya.model.enums.EstadoReserva;
import pe.edu.utp.tucanchaya.pattern.decorator.CalculadorTotal;
import pe.edu.utp.tucanchaya.pattern.decorator.CargoServicioDecorator;
import pe.edu.utp.tucanchaya.pattern.decorator.DescuentoPromocionDecorator;
import pe.edu.utp.tucanchaya.pattern.decorator.TotalBase;
import pe.edu.utp.tucanchaya.pattern.strategy.EstrategiaTarifa;
import pe.edu.utp.tucanchaya.pattern.strategy.SelectorTarifa;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

/**
 * Patrón Builder (creacional).
 * <p>
 * Problema: una {@link Reserva} se arma con muchas piezas (usuario, bloques, detalles,
 * promoción opcional, código, total) y debe quedar siempre consistente.
 * <p>
 * Solución: un constructor paso a paso que valida los datos mínimos, genera los detalles
 * con la tarifa correcta (Strategy) y calcula el total (Decorator).
 */
public class ReservaBuilder {

    private final SelectorTarifa selectorTarifa;
    private final List<Disponibilidad> bloques = new ArrayList<>();
    private Usuario usuario;
    private Promocion promocion;

    public ReservaBuilder(SelectorTarifa selectorTarifa) {
        this.selectorTarifa = selectorTarifa;
    }

    public ReservaBuilder conUsuario(Usuario usuario) {
        this.usuario = usuario;
        return this;
    }

    public ReservaBuilder agregarBloque(Disponibilidad bloque) {
        this.bloques.add(bloque);
        return this;
    }

    public ReservaBuilder conPromocion(Promocion promocion) {
        this.promocion = promocion;
        return this;
    }

    /**
     * Construye la reserva en estado PENDIENTE con sus detalles y total calculados.
     *
     * @return reserva lista para persistir
     * @throws IllegalStateException si falta el usuario o no hay bloques
     */
    public Reserva build() {
        if (usuario == null) {
            throw new IllegalStateException("La reserva necesita un usuario");
        }
        if (bloques.isEmpty()) {
            throw new IllegalStateException("La reserva necesita al menos un bloque horario");
        }

        Reserva reserva = new Reserva();
        reserva.setCodigo(generarCodigo());
        reserva.setFechaCreacion(LocalDateTime.now());
        reserva.setEstado(EstadoReserva.PENDIENTE);
        reserva.setUsuario(usuario);
        reserva.setPromocion(promocion);

        for (Disponibilidad bloque : bloques) {
            reserva.getDetalles().add(crearDetalle(reserva, bloque));
        }

        CalculadorTotal total = new TotalBase(reserva.getDetalles());
        if (promocion != null) {
            total = new DescuentoPromocionDecorator(total, promocion);
        }
        total = new CargoServicioDecorator(total);
        reserva.setTotal(total.calcular());
        return reserva;
    }

    private DetalleReserva crearDetalle(Reserva reserva, Disponibilidad bloque) {
        EstrategiaTarifa tarifa = selectorTarifa.seleccionar(bloque);
        BigDecimal precioHora = tarifa.precioPorHora(bloque.getCancha(), bloque);
        long minutos = Duration.between(bloque.getHoraInicio(), bloque.getHoraFin()).toMinutes();
        BigDecimal horas = BigDecimal.valueOf(minutos).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

        DetalleReserva detalle = new DetalleReserva(precioHora, precioHora.multiply(horas).setScale(2, RoundingMode.HALF_UP));
        detalle.setReserva(reserva);
        detalle.setDisponibilidad(bloque);
        return detalle;
    }

    private String generarCodigo() {
        return "RES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
