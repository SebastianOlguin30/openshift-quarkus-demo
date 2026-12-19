package cl.datco.focus.domain;

/**
 * Solicitud de dimensionamiento cloud-native para clientes de la Unidad Focus.
 *
 * <p><b>SOLID — SRP (Single Responsibility Principle):</b> Encapsula únicamente
 * los datos de entrada y las invariantes de validación de la solicitud de sizing.
 */
public record SizingRequest(
        String clientName,
        int microservicesCount,
        boolean requiresHighAvailability,
        boolean legacyJavaMigration) {

    /**
     * Valida las reglas mínimas de consistencia de la solicitud.
     *
     * @throws IllegalArgumentException si {@code clientName} está vacío o nulo,
     *                                  o si {@code microservicesCount <= 0}.
     */
    public void validate() {
        if (clientName == null || clientName.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente (clientName) es obligatorio.");
        }
        if (microservicesCount <= 0) {
            throw new IllegalArgumentException("La cantidad de microservicios (microservicesCount) debe ser mayor a 0.");
        }
    }
}
