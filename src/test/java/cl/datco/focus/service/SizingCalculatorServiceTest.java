package cl.datco.focus.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import cl.datco.focus.domain.SizingAccumulator;
import cl.datco.focus.domain.SizingEstimate;
import cl.datco.focus.domain.SizingRequest;
import cl.datco.focus.ports.SizingRule;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas unitarias con Mockito para {@link SizingCalculatorService} y las reglas OCP.
 */
@ExtendWith(MockitoExtension.class)
class SizingCalculatorServiceTest {

    private WorkloadTierRule workloadTierRule;
    private EfficiencySavingsRule efficiencySavingsRule;
    private SizingCalculatorService calculatorService;

    @BeforeEach
    void setUp() {
        workloadTierRule = new WorkloadTierRule();
        efficiencySavingsRule = new EfficiencySavingsRule();
        calculatorService = new SizingCalculatorService(List.of(workloadTierRule, efficiencySavingsRule));
    }

    @Test
    void calculate_shouldComputeGrowthHaLegacyMigrationEstimate() {
        SizingRequest request = new SizingRequest("  Banco Andino Chile  ", 22, true, true);

        SizingEstimate estimate = calculatorService.calculate(request);

        assertEquals("Banco Andino Chile", estimate.clientName());
        assertEquals("Growth Enterprise HA", estimate.recommendedTier());
        assertEquals(5, estimate.estimatedWorkerNodes());
        assertEquals(70, estimate.estimatedRamSavingsPercent());
        assertTrue(estimate.recommendations().size() >= 4);
        assertEquals("WorkloadTierRule", workloadTierRule.ruleName());
        assertEquals("EfficiencySavingsRule", efficiencySavingsRule.ruleName());
    }

    @Test
    void calculate_shouldComputeStarterNonHaAndNonLegacyEstimate() {
        SizingRequest request = new SizingRequest("Fintech Sur", 6, false, false);

        SizingEstimate estimate = calculatorService.calculate(request);

        assertEquals("Fintech Sur", estimate.clientName());
        assertEquals("Starter Cloud-Native", estimate.recommendedTier());
        assertEquals(2, estimate.estimatedWorkerNodes());
        assertEquals(35, estimate.estimatedRamSavingsPercent());
        assertEquals(2, estimate.recommendations().size());
    }

    @Test
    void calculate_shouldComputeMissionCriticalScaleEstimate() {
        SizingRequest request = new SizingRequest("Retail Nacional", 40, true, true);

        SizingEstimate estimate = calculatorService.calculate(request);

        assertEquals("Mission-Critical HA Scale", estimate.recommendedTier());
        assertEquals(8, estimate.estimatedWorkerNodes());
        assertEquals(70, estimate.estimatedRamSavingsPercent());
        assertTrue(estimate.recommendations().stream().anyMatch(r -> r.contains("Ansible Automation Platform")));
    }

    @Test
    void calculate_shouldThrowIllegalArgumentException_whenClientNameIsBlankOrNull() {
        SizingRequest blankClient = new SizingRequest("   ", 10, false, false);
        SizingRequest nullClient = new SizingRequest(null, 10, false, false);

        assertThrows(IllegalArgumentException.class, () -> calculatorService.calculate(blankClient));
        assertThrows(IllegalArgumentException.class, () -> calculatorService.calculate(nullClient));
    }

    @Test
    void calculate_shouldThrowIllegalArgumentException_whenMicroservicesCountIsNotPositiveOrRequestNull() {
        SizingRequest zeroServices = new SizingRequest("Cliente Demo", 0, false, false);
        SizingRequest negativeServices = new SizingRequest("Cliente Demo", -3, true, true);

        assertThrows(IllegalArgumentException.class, () -> calculatorService.calculate(zeroServices));
        assertThrows(IllegalArgumentException.class, () -> calculatorService.calculate(negativeServices));
        assertThrows(IllegalArgumentException.class, () -> calculatorService.calculate(null));
    }

    @Test
    void calculate_shouldSupportOcpExtensionWithAdditionalMockRuleWithoutModifyingService() {
        SizingRule complianceRule = mock(SizingRule.class);
        doAnswer(invocation -> {
            SizingAccumulator acc = invocation.getArgument(1);
            acc.addWorkerNodes(1);
            acc.addRamSavingsPercent(5);
            acc.addRecommendation("Habilitar Red Hat Advanced Cluster Security (RHACS) para cumplimiento normativo.");
            return null;
        }).when(complianceRule).apply(any(SizingRequest.class), any(SizingAccumulator.class));

        SizingCalculatorService extendedService = new SizingCalculatorService(
                List.of(workloadTierRule, efficiencySavingsRule, complianceRule)
        );
        SizingRequest request = new SizingRequest("Aseguradora Pacífico", 8, true, true);

        SizingEstimate estimate = extendedService.calculate(request);

        verify(complianceRule).apply(eq(request), any(SizingAccumulator.class));
        assertEquals("Starter HA Cloud-Native", estimate.recommendedTier());
        assertEquals(4, estimate.estimatedWorkerNodes());
        assertEquals(65, estimate.estimatedRamSavingsPercent());
        assertTrue(estimate.recommendations().stream().anyMatch(r -> r.contains("RHACS")));
    }
}
