package pe.edu.utp.tucanchaya.pattern.decorator;

import java.math.BigDecimal;
import java.util.List;
import pe.edu.utp.tucanchaya.model.DetalleReserva;

/**
 * Componente concreto: suma los subtotales de los detalles de la reserva.
 */
public class TotalBase implements CalculadorTotal {

    private final List<DetalleReserva> detalles;

    public TotalBase(List<DetalleReserva> detalles) {
        this.detalles = detalles;
    }

    @Override
    public BigDecimal calcular() {
        return detalles.stream()
                .map(DetalleReserva::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public String descripcion() {
        return "Subtotal de bloques";
    }
}
