package cl.datco.focus.ports;

import cl.datco.focus.domain.SizingAccumulator;
import cl.datco.focus.domain.SizingRequest;

/**
 * Contrato extensible para reglas de evaluación de dimensionamiento cloud-native.
 *
 * <p><b>SOLID — OCP (Open/Closed Principle) &amp; LSP (Liskov Substitution Principle):</b>
 * Permite incorporar nuevas reglas de cálculo registrando implementaciones adicionales
 * sin modificar {@code SizingCalculatorService}; cualquier implementación es intercambiable.
 */
public interface SizingRule {

    String ruleName();

    void apply(SizingRequest request, SizingAccumulator accumulator);
}
