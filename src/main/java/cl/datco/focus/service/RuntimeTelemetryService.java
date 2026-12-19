package cl.datco.focus.service;

import cl.datco.focus.domain.RuntimeMetrics;
import cl.datco.focus.ports.RuntimeMetricsProvider;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Servicio de aplicación que construye la telemetría del runtime Quarkus y valida
 * el cumplimiento del presupuesto de memoria (&lt; 80 MB RAM) para OpenShift Local.
 *
 * <p><b>SOLID — SRP (Single Responsibility Principle) &amp; DIP (Dependency Inversion Principle):</b>
 * Depende exclusivamente de la abstracción {@link RuntimeMetricsProvider} inyectada por constructor.
 */
@ApplicationScoped
public class RuntimeTelemetryService {

    public static final String RUNTIME_NAME = "Quarkus Cloud-Native (Java 21)";
    public static final String APP_VERSION = "1.0.0";
    public static final long MEMORY_BUDGET_MB = 80L;

    private final RuntimeMetricsProvider metricsProvider;

    @Inject
    public RuntimeTelemetryService(RuntimeMetricsProvider metricsProvider) {
        this.metricsProvider = metricsProvider;
    }

    /**
     * Recopila las métricas actuales del pod y determina si se mantiene bajo el umbral de 80 MB.
     *
     * @return instantánea inmutable de {@link RuntimeMetrics}.
     */
    public RuntimeMetrics captureMetrics() {
        long usedMemoryMb = metricsProvider.getUsedMemoryMb();
        long maxMemoryMb = metricsProvider.getMaxMemoryMb();
        long uptimeMs = metricsProvider.getUptimeMs();
        String hostname = metricsProvider.getHostname();
        boolean withinMemoryBudget = usedMemoryMb < MEMORY_BUDGET_MB;

        return new RuntimeMetrics(
                hostname,
                RUNTIME_NAME,
                usedMemoryMb,
                maxMemoryMb,
                uptimeMs,
                APP_VERSION,
                withinMemoryBudget
        );
    }
}
