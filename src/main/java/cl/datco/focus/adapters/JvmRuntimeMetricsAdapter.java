package cl.datco.focus.adapters;

import cl.datco.focus.ports.RuntimeMetricsProvider;
import jakarta.enterprise.context.ApplicationScoped;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Adaptador de infraestructura que obtiene métricas reales desde la JVM y el entorno OpenShift.
 *
 * <p><b>SOLID — DIP (Dependency Inversion Principle) &amp; LSP (Liskov Substitution Principle):</b>
 * Implementa el puerto {@link RuntimeMetricsProvider} encapsulando los detalles de
 * {@link Runtime}, {@link ManagementFactory} y variables de entorno del pod.
 */
@ApplicationScoped
public class JvmRuntimeMetricsAdapter implements RuntimeMetricsProvider {

    private static final long BYTES_PER_MB = 1024L * 1024L;

    @Override
    public String getHostname() {
        String envHostname = System.getenv("HOSTNAME");
        if (envHostname != null && !envHostname.isBlank()) {
            return envHostname.trim();
        }
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "unknown-pod";
        }
    }

    @Override
    public long getUsedMemoryMb() {
        Runtime runtime = Runtime.getRuntime();
        long usedBytes = runtime.totalMemory() - runtime.freeMemory();
        return Math.max(0L, usedBytes / BYTES_PER_MB);
    }

    @Override
    public long getMaxMemoryMb() {
        return Runtime.getRuntime().maxMemory() / BYTES_PER_MB;
    }

    @Override
    public long getUptimeMs() {
        return ManagementFactory.getRuntimeMXBean().getUptime();
    }
}
