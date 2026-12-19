package cl.datco.focus.service;

import cl.datco.focus.domain.SizingAccumulator;
import cl.datco.focus.domain.SizingRequest;
import cl.datco.focus.ports.SizingRule;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Regla de dimensionamiento encargada de calcular nodos worker y tier de plataforma OpenShift.
 *
 * <p><b>SOLID — SRP (Single Responsibility Principle) &amp; OCP (Open/Closed Principle):</b>
 * Se enfoca exclusivamente en estimar capacidad de cómputo y resiliencia según cantidad
 * de microservicios y requerimiento de alta disponibilidad, extendiendo el motor vía {@link SizingRule}.
 */
@ApplicationScoped
public class WorkloadTierRule implements SizingRule {

    @Override
    public String ruleName() {
        return "WorkloadTierRule";
    }

    @Override
    public void apply(SizingRequest request, SizingAccumulator accumulator) {
        int microservices = request.microservicesCount();
        int baseNodes;
        String tier;

        if (microservices <= 10) {
            baseNodes = 2;
            tier = request.requiresHighAvailability() ? "Starter HA Cloud-Native" : "Starter Cloud-Native";
        } else if (microservices <= 30) {
            baseNodes = 4;
            tier = request.requiresHighAvailability() ? "Growth Enterprise HA" : "Growth Enterprise";
        } else {
            baseNodes = Math.max(6, (int) Math.ceil(microservices / 8.0) + 2);
            tier = request.requiresHighAvailability() ? "Mission-Critical HA Scale" : "Mission-Critical Scale";
        }

        int finalNodes = request.requiresHighAvailability() ? Math.max(3, baseNodes + 1) : baseNodes;
        accumulator.addWorkerNodes(finalNodes);
        accumulator.setRecommendedTier(tier);

        if (request.requiresHighAvailability()) {
            accumulator.addRecommendation(
                    "Desplegar topología multi-AZ en OpenShift con al menos " + finalNodes
                            + " nodos worker y PodDisruptionBudgets para garantizar Alta Disponibilidad."
            );
        } else {
            accumulator.addRecommendation(
                    "Iniciar con " + finalNodes
                            + " nodos worker en OpenShift y habilitar HorizontalPodAutoscaler (HPA) para escalamiento elástico."
            );
        }
    }
}
