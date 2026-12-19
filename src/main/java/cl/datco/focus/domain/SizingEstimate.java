package cl.datco.focus.domain;

import java.util.List;

/**
 * Resultado inmutable del cálculo de dimensionamiento cloud-native.
 *
 * <p><b>SOLID — SRP (Single Responsibility Principle):</b> Representa exclusivamente
 * el resultado consolidado de capacidad, ahorro estimado y recomendaciones técnicas.
 */
public record SizingEstimate(
        String clientName,
        String recommendedTier,
        int estimatedWorkerNodes,
        int estimatedRamSavingsPercent,
        List<String> recommendations) {

    public SizingEstimate {
        recommendations = recommendations == null ? List.of() : List.copyOf(recommendations);
    }
}
