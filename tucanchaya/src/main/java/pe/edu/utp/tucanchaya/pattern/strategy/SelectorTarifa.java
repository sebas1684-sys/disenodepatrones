package pe.edu.utp.tucanchaya.pattern.strategy;

import java.util.List;
import org.springframework.stereotype.Component;
import pe.edu.utp.tucanchaya.model.Disponibilidad;

/**
 * Contexto del patrón Strategy: elige la estrategia que corresponde a cada bloque.
 * El orden de la lista define la prioridad (hora punta, fin de semana, normal).
 */
@Component
public class SelectorTarifa {

    private final List<EstrategiaTarifa> estrategias = List.of(
            new TarifaHoraPunta(),
            new TarifaFinDeSemana(),
            new TarifaNormal());

    /**
     * Devuelve la primera estrategia cuya condición se cumple para el bloque.
     *
     * @param bloque franja horaria a tarifar
     * @return estrategia aplicable (siempre existe, la normal es el valor por defecto)
     */
    public EstrategiaTarifa seleccionar(Disponibilidad bloque) {
        return estrategias.stream()
                .filter(e -> e.aplica(bloque))
                .findFirst()
                .orElseThrow();
    }
}
