package cl.datco.focus.ports;

/**
 * Puerto de salida para la obtención de métricas de ejecución del contenedor/JVM.
 *
 * <p><b>SOLID — ISP (Interface Segregation Principle) &amp; DIP (Dependency Inversion Principle):</b>
 * Expone un contrato minimalista dedicado únicamente a telemetría de runtime,
 * desacoplando los servicios de negocio de las APIs concretas de la JVM y el sistema operativo.
 */
public interface RuntimeMetricsProvider {

    String getHostname();

    long getUsedMemoryMb();

    long getMaxMemoryMb();

    long getUptimeMs();
}
