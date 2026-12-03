package pe.edu.utp.tucanchaya.pattern.singleton;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Patrón Singleton (creacional).
 * <p>
 * Problema: las reglas globales del negocio (anticipación mínima para cancelar,
 * máximo de bloques por reserva, cargo por servicio, horas punta) deben ser las
 * mismas para todo el sistema. Tener varias copias podría generar cálculos distintos.
 * <p>
 * Solución: una única instancia, con inicialización perezosa y segura entre hilos
 * (double-checked locking).
 */
public final class ConfiguracionSistema {

    private static volatile ConfiguracionSistema instancia;

    private int horasMinimasCancelacion = 2;
    private int maxBloquesPorReserva = 4;
    private BigDecimal porcentajeCargoServicio = new BigDecimal("5");
    private LocalTime inicioHoraPunta = LocalTime.of(18, 0);
    private LocalTime finHoraPunta = LocalTime.of(22, 0);
    private String moneda = "PEN";

    private ConfiguracionSistema() {
    }

    /**
     * Devuelve la única instancia de la configuración, creándola si aún no existe.
     *
     * @return instancia global de {@link ConfiguracionSistema}
     */
    public static ConfiguracionSistema getInstance() {
        if (instancia == null) {
            synchronized (ConfiguracionSistema.class) {
                if (instancia == null) {
                    instancia = new ConfiguracionSistema();
                }
            }
        }
        return instancia;
    }

    public int getHorasMinimasCancelacion() {
        return horasMinimasCancelacion;
    }

    public void setHorasMinimasCancelacion(int horasMinimasCancelacion) {
        this.horasMinimasCancelacion = horasMinimasCancelacion;
    }

    public int getMaxBloquesPorReserva() {
        return maxBloquesPorReserva;
    }

    public void setMaxBloquesPorReserva(int maxBloquesPorReserva) {
        this.maxBloquesPorReserva = maxBloquesPorReserva;
    }

    public BigDecimal getPorcentajeCargoServicio() {
        return porcentajeCargoServicio;
    }

    public void setPorcentajeCargoServicio(BigDecimal porcentajeCargoServicio) {
        this.porcentajeCargoServicio = porcentajeCargoServicio;
    }

    public LocalTime getInicioHoraPunta() {
        return inicioHoraPunta;
    }

    public void setInicioHoraPunta(LocalTime inicioHoraPunta) {
        this.inicioHoraPunta = inicioHoraPunta;
    }

    public LocalTime getFinHoraPunta() {
        return finHoraPunta;
    }

    public void setFinHoraPunta(LocalTime finHoraPunta) {
        this.finHoraPunta = finHoraPunta;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }
}
