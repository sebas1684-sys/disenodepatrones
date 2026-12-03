package pe.edu.utp.tucanchaya.pattern;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import pe.edu.utp.tucanchaya.model.Cancha;
import pe.edu.utp.tucanchaya.model.Disponibilidad;
import pe.edu.utp.tucanchaya.model.enums.EstadoCancha;
import pe.edu.utp.tucanchaya.model.enums.EstadoDisponibilidad;
import pe.edu.utp.tucanchaya.pattern.strategy.EstrategiaTarifa;
import pe.edu.utp.tucanchaya.pattern.strategy.SelectorTarifa;
import pe.edu.utp.tucanchaya.pattern.strategy.TarifaFinDeSemana;
import pe.edu.utp.tucanchaya.pattern.strategy.TarifaHoraPunta;
import pe.edu.utp.tucanchaya.pattern.strategy.TarifaNormal;

class TarifaStrategyTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 12, 7);
    private static final LocalDate SABADO = LocalDate.of(2026, 12, 5);

    private final SelectorTarifa selector = new SelectorTarifa();
    private final Cancha cancha = new Cancha("Cancha 1", 14, new BigDecimal("100.00"), EstadoCancha.ACTIVA);

    private Disponibilidad bloque(LocalDate fecha, int hora) {
        return new Disponibilidad(fecha, LocalTime.of(hora, 0), LocalTime.of(hora + 1, 0),
                EstadoDisponibilidad.DISPONIBLE);
    }

    @Test
    void diaDeSemanaFueraDeHoraPuntaUsaTarifaNormal() {
        Disponibilidad b = bloque(LUNES, 10);

        EstrategiaTarifa tarifa = selector.seleccionar(b);

        assertThat(tarifa).isInstanceOf(TarifaNormal.class);
        assertThat(tarifa.precioPorHora(cancha, b)).isEqualByComparingTo("100.00");
    }

    @Test
    void horaPuntaAplicaRecargoDel25PorCiento() {
        Disponibilidad b = bloque(LUNES, 19);

        EstrategiaTarifa tarifa = selector.seleccionar(b);

        assertThat(tarifa).isInstanceOf(TarifaHoraPunta.class);
        assertThat(tarifa.precioPorHora(cancha, b)).isEqualByComparingTo("125.00");
    }

    @Test
    void finDeSemanaFueraDeHoraPuntaAplicaRecargoDel15PorCiento() {
        Disponibilidad b = bloque(SABADO, 10);

        EstrategiaTarifa tarifa = selector.seleccionar(b);

        assertThat(tarifa).isInstanceOf(TarifaFinDeSemana.class);
        assertThat(tarifa.precioPorHora(cancha, b)).isEqualByComparingTo("115.00");
    }

    @Test
    void horaPuntaTienePrioridadSobreFinDeSemana() {
        assertThat(selector.seleccionar(bloque(SABADO, 20))).isInstanceOf(TarifaHoraPunta.class);
    }
}
