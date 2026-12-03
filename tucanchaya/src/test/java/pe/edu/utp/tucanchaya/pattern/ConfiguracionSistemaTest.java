package pe.edu.utp.tucanchaya.pattern;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import pe.edu.utp.tucanchaya.pattern.singleton.ConfiguracionSistema;

class ConfiguracionSistemaTest {

    @Test
    void getInstanceDevuelveSiempreLaMismaInstancia() {
        ConfiguracionSistema a = ConfiguracionSistema.getInstance();
        ConfiguracionSistema b = ConfiguracionSistema.getInstance();

        assertThat(a).isSameAs(b);
    }

    @Test
    void tieneValoresPorDefectoDelNegocio() {
        ConfiguracionSistema config = ConfiguracionSistema.getInstance();

        assertThat(config.getHorasMinimasCancelacion()).isEqualTo(2);
        assertThat(config.getMaxBloquesPorReserva()).isEqualTo(4);
        assertThat(config.getMoneda()).isEqualTo("PEN");
    }
}
