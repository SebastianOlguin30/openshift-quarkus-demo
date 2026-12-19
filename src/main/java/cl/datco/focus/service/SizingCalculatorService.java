package cl.datco.focus.service;

import cl.datco.focus.domain.SizingAccumulator;
import cl.datco.focus.domain.SizingEstimate;
import cl.datco.focus.domain.SizingRequest;
import cl.datco.focus.ports.SizingRule;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import java.util.List;

/**
 * Servicio orquestador para el cálculo de dimensionamiento cloud-native de la Unidad Focus.
 *
 * <p><b>SOLID — SRP, OCP &amp; DIP:</b> Coordina la validación de la solicitud y la ejecución
 * secuencial de reglas inyectadas por abstracción ({@link SizingRule}). Está cerrado a
 * modificaciones cuando surgen nuevos criterios de cálculo y abierto a extensión mediante CDI.
 */
@ApplicationScoped
public class SizingCalculatorService {

    private final List<SizingRule> rules;

    /**
     * Constructor CDI que recolecta dinámicamente todas las implementaciones de {@link SizingRule}.
     *
     * @param rules instancias CDI disponibles de {@link SizingRule}.
     */
    @Inject
    public SizingCalculatorService(Instance<SizingRule> rules) {
        this(rules.stream().toList());
    }

    /**
     * Constructor explícito orientado a inyección directa y pruebas unitarias puras con Mockito.
     *
     * @param rules lista ordenada de reglas de dimensionamiento a evaluar.
     */
    public SizingCalculatorService(List<SizingRule> rules) {
        this.rules = rules == null ? List.of() : List.copyOf(rules);
    }

    /**
     * Valida la solicitud, ejecuta cada {@link SizingRule} registrada y retorna la estimación final.
     *
     * @param request parámetros de entrada del cliente.
     * @return estimación inmutable de nodos, ahorro de RAM y recomendaciones.
     * @throws IllegalArgumentException si la solicitud es nula o incumple reglas de validación.
     */
    public SizingEstimate calculate(SizingRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La solicitud de dimensionamiento no puede ser nula.");
        }
        request.validate();

        SizingAccumulator accumulator = new SizingAccumulator();
        for (SizingRule rule : rules) {
            rule.apply(request, accumulator);
        }

        return new SizingEstimate(
                request.clientName().trim(),
                accumulator.getRecommendedTier(),
                accumulator.getWorkerNodes(),
                accumulator.getRamSavingsPercent(),
                accumulator.getRecommendations()
        );
    }
}
