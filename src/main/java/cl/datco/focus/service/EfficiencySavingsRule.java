package cl.datco.focus.service;

import cl.datco.focus.domain.SizingAccumulator;
import cl.datco.focus.domain.SizingRequest;
import cl.datco.focus.ports.SizingRule;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Regla de eficiencia que estima el ahorro de RAM al modernizar cargas Java con Quarkus.
 *
 * <p><b>SOLID — SRP (Single Responsibility Principle) &amp; OCP (Open/Closed Principle):</b>
 * Evalúa exclusivamente el impacto de eficiencia en memoria y operación de contenedores,
 * participando de forma modular y desacoplada a través de {@link SizingRule}.
 */
@ApplicationScoped
public class EfficiencySavingsRule implements SizingRule {

    @Override
    public String ruleName() {
        return "EfficiencySavingsRule";
    }

    @Override
    public void apply(SizingRequest request, SizingAccumulator accumulator) {
        if (request.legacyJavaMigration()) {
            int savings = request.microservicesCount() >= 15 ? 70 : 60;
            accumulator.addRamSavingsPercent(savings);
            accumulator.addRecommendation(
                    "Migrar aplicaciones Java tradicionales a Red Hat Build of Quarkus (Java 21) para reducir el consumo de RAM en ~"
                            + savings + "% y acelerar el arranque a menos de 2 segundos."
            );
            accumulator.addRecommendation(
                    "Aplicar perfiles JVM livianos (-Xms16m -Xmx48m -XX:+UseSerialGC) sobre UBI 9 OpenJDK 21 para maximizar la densidad de pods en OpenShift."
            );
        } else {
            int savings = 35;
            accumulator.addRamSavingsPercent(savings);
            accumulator.addRecommendation(
                    "Estandarizar microservicios cloud-native en Quarkus sobre UBI 9 para mantener cada pod bajo 80 MB de RAM y reducir costos de cómputo en ~"
                            + savings + "%."
            );
        }

        if (request.microservicesCount() >= 20) {
            accumulator.addRecommendation(
                    "Integrar Ansible Automation Platform y OpenShift GitOps para automatizar aprovisionamiento y gobierno de más de 20 microservicios."
            );
        }
    }
}
