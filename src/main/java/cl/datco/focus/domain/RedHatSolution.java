package cl.datco.focus.domain;

/**
 * Modelo de dominio inmutable para una solución del portafolio Red Hat.
 *
 * <p><b>SOLID — SRP (Single Responsibility Principle):</b> Representa los atributos
 * esenciales de una solución tecnológica sin lógica de acceso a datos ni presentación.
 */
public record RedHatSolution(
        String id,
        String name,
        String category,
        String valueProposition) {
}
