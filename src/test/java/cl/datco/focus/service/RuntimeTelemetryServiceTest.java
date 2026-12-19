package cl.datco.focus.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.datco.focus.domain.RuntimeMetrics;
import cl.datco.focus.ports.RuntimeMetricsProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas unitarias puras con Mockito para {@link RuntimeTelemetryService}.
 */
@ExtendWith(MockitoExtension.class)
class RuntimeTelemetryServiceTest {

    @Mock
    private RuntimeMetricsProvider metricsProvider;

    private RuntimeTelemetryService telemetryService;

    @BeforeEach
    void setUp() {
        telemetryService = new RuntimeTelemetryService(metricsProvider);
    }

    @Test
    void captureMetrics_shouldReturnWithinMemoryBudgetTrue_whenUsedMemoryIsBelow80Mb() {
        when(metricsProvider.getHostname()).thenReturn("focus-demo-pod-01");
        when(metricsProvider.getUsedMemoryMb()).thenReturn(34L);
        when(metricsProvider.getMaxMemoryMb()).thenReturn(48L);
        when(metricsProvider.getUptimeMs()).thenReturn(1_450L);

        RuntimeMetrics metrics = telemetryService.captureMetrics();

        assertEquals("focus-demo-pod-01", metrics.podHostname());
        assertEquals("Quarkus Cloud-Native (Java 21)", metrics.runtimeName());
        assertEquals(34L, metrics.usedMemoryMb());
        assertEquals(48L, metrics.maxMemoryMb());
        assertEquals(1_450L, metrics.uptimeMs());
        assertEquals("1.0.0", metrics.version());
        assertTrue(metrics.withinMemoryBudget());

        verify(metricsProvider).getHostname();
        verify(metricsProvider).getUsedMemoryMb();
        verify(metricsProvider).getMaxMemoryMb();
        verify(metricsProvider).getUptimeMs();
    }

    @Test
    void captureMetrics_shouldReturnWithinMemoryBudgetFalse_whenUsedMemoryExceedsOrEquals80Mb() {
        when(metricsProvider.getHostname()).thenReturn("focus-demo-pod-02");
        when(metricsProvider.getUsedMemoryMb()).thenReturn(92L);
        when(metricsProvider.getMaxMemoryMb()).thenReturn(128L);
        when(metricsProvider.getUptimeMs()).thenReturn(5_200L);

        RuntimeMetrics metrics = telemetryService.captureMetrics();

        assertEquals("focus-demo-pod-02", metrics.podHostname());
        assertEquals(92L, metrics.usedMemoryMb());
        assertEquals(128L, metrics.maxMemoryMb());
        assertEquals(5_200L, metrics.uptimeMs());
        assertFalse(metrics.withinMemoryBudget());
    }

    @Test
    void captureMetrics_shouldReturnWithinMemoryBudgetFalse_atExact80MbBoundary() {
        when(metricsProvider.getHostname()).thenReturn("focus-demo-pod-boundary");
        when(metricsProvider.getUsedMemoryMb()).thenReturn(80L);
        when(metricsProvider.getMaxMemoryMb()).thenReturn(128L);
        when(metricsProvider.getUptimeMs()).thenReturn(1_000L);

        RuntimeMetrics metrics = telemetryService.captureMetrics();

        assertFalse(metrics.withinMemoryBudget());
    }
}
