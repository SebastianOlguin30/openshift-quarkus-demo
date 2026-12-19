package cl.datco.focus.domain;

/**
 * Instantánea inmutable de métricas de ejecución del pod Quarkus en OpenShift.
 *
 * <p><b>SOLID — SRP (Single Responsibility Principle):</b> Modela únicamente el
 * estado de telemetría del runtime y si cumple el presupuesto de memoria (&lt; 80 MB).
 */
public record RuntimeMetrics(
        String podHostname,
        String runtimeName,
        long usedMemoryMb,
        long maxMemoryMb,
        long uptimeMs,
        String version,
        boolean withinMemoryBudget) {
}
