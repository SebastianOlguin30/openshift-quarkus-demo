package cl.datco.focus.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Acumulador mutable utilizado durante la evaluación encadenada de reglas de sizing.
 *
 * <p><b>SOLID — SRP (Single Responsibility Principle):</b> Centraliza la acumulación
 * progresiva de nodos worker, porcentaje de ahorro de RAM, tier y recomendaciones
 * antes de construir el objeto inmutable {@link SizingEstimate}.
 */
public class SizingAccumulator {

    private static final int MAX_SAVINGS_PERCENT = 90;

    private String recommendedTier = "Starter Cloud-Native";
    private int workerNodes;
    private int ramSavingsPercent;
    private final List<String> recommendations = new ArrayList<>();

    public String getRecommendedTier() {
        return recommendedTier;
    }

    public void setRecommendedTier(String recommendedTier) {
        if (recommendedTier != null && !recommendedTier.isBlank()) {
            this.recommendedTier = recommendedTier;
        }
    }

    public int getWorkerNodes() {
        return workerNodes;
    }

    public void addWorkerNodes(int nodes) {
        this.workerNodes = Math.max(0, this.workerNodes + nodes);
    }

    public int getRamSavingsPercent() {
        return ramSavingsPercent;
    }

    public void addRamSavingsPercent(int savingsPercent) {
        int updated = this.ramSavingsPercent + savingsPercent;
        this.ramSavingsPercent = Math.max(0, Math.min(MAX_SAVINGS_PERCENT, updated));
    }

    public List<String> getRecommendations() {
        return List.copyOf(recommendations);
    }

    public void addRecommendation(String recommendation) {
        if (recommendation != null && !recommendation.isBlank()) {
            this.recommendations.add(recommendation);
        }
    }
}
