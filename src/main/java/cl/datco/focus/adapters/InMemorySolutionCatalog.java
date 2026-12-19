package cl.datco.focus.adapters;

import cl.datco.focus.domain.RedHatSolution;
import cl.datco.focus.ports.SolutionCatalogPort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

/**
 * Adaptador en memoria con el portafolio clave de Red Hat ofrecido por Unidad Focus.
 *
 * <p><b>SOLID — DIP (Dependency Inversion Principle) &amp; LSP (Liskov Substitution Principle):</b>
 * Cumple el contrato {@link SolutionCatalogPort} y puede reemplazarse por un repositorio
 * persistente o cliente HTTP sin alterar la capa de recursos ni servicios.
 */
@ApplicationScoped
public class InMemorySolutionCatalog implements SolutionCatalogPort {

    private static final List<RedHatSolution> SOLUTIONS = List.of(
            new RedHatSolution(
                    "ocp",
                    "OpenShift Container Platform",
                    "Kubernetes",
                    "Plataforma empresarial de Kubernetes para nube híbrida con seguridad integrada, CI/CD, GitOps y operación automatizada de contenedores."
            ),
            new RedHatSolution(
                    "rhel",
                    "Red Hat Enterprise Linux",
                    "Operating System",
                    "Sistema operativo empresarial certificado y endurecido que entrega una base estable, segura y consistente para cargas críticas y contenedores UBI."
            ),
            new RedHatSolution(
                    "aap",
                    "Ansible Automation Platform",
                    "Automation",
                    "Automatización empresarial de extremo a extremo para infraestructura como código, cumplimiento continuo y operaciones Day-2 a escala."
            ),
            new RedHatSolution(
                    "rhbq",
                    "Red Hat Build of Quarkus",
                    "Application Runtime",
                    "Runtime Java cloud-native optimizado para Kubernetes y OpenShift con huella menor a 80 MB de RAM y arranques por debajo de 2 segundos."
            )
    );

    @Override
    public List<RedHatSolution> findAll() {
        return SOLUTIONS;
    }

    @Override
    public List<RedHatSolution> findByCategory(String category) {
        if (category == null || category.isBlank()) {
            return SOLUTIONS;
        }
        String normalized = category.trim();
        return SOLUTIONS.stream()
                .filter(solution -> solution.category().equalsIgnoreCase(normalized))
                .toList();
    }
}
