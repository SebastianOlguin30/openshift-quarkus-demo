package cl.datco.focus.ports;

import cl.datco.focus.domain.RedHatSolution;
import java.util.List;

/**
 * Puerto de salida para consultar el catálogo de soluciones Red Hat de la Unidad Focus.
 *
 * <p><b>SOLID — ISP (Interface Segregation Principle) &amp; DIP (Dependency Inversion Principle):</b>
 * Define únicamente operaciones de consulta de solo lectura, permitiendo sustituir
 * el origen de datos sin afectar los recursos REST ni los casos de uso.
 */
public interface SolutionCatalogPort {

    List<RedHatSolution> findAll();

    List<RedHatSolution> findByCategory(String category);
}
