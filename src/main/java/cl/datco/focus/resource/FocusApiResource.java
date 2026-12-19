package cl.datco.focus.resource;

import cl.datco.focus.domain.RedHatSolution;
import cl.datco.focus.domain.RuntimeMetrics;
import cl.datco.focus.domain.SizingEstimate;
import cl.datco.focus.domain.SizingRequest;
import cl.datco.focus.ports.SolutionCatalogPort;
import cl.datco.focus.service.RuntimeTelemetryService;
import cl.datco.focus.service.SizingCalculatorService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

/**
 * Recurso REST principal de la Unidad Focus (Grupo Datco Chile) bajo {@code /api/v1}.
 *
 * <p><b>SOLID — SRP (Single Responsibility Principle) &amp; DIP (Dependency Inversion Principle):</b>
 * Actúa únicamente como adaptador HTTP/JSON delegando la lógica de negocio a servicios
 * y puertos inyectados por constructor.
 */
@Path("/api/v1")
@Produces(MediaType.APPLICATION_JSON)
public class FocusApiResource {

    private final RuntimeTelemetryService telemetryService;
    private final SizingCalculatorService sizingCalculatorService;
    private final SolutionCatalogPort solutionCatalog;

    @Inject
    public FocusApiResource(
            RuntimeTelemetryService telemetryService,
            SizingCalculatorService sizingCalculatorService,
            SolutionCatalogPort solutionCatalog) {
        this.telemetryService = telemetryService;
        this.sizingCalculatorService = sizingCalculatorService;
        this.solutionCatalog = solutionCatalog;
    }

    /**
     * Expone telemetría en vivo del pod Quarkus y verificación de presupuesto &lt; 80 MB RAM.
     */
    @GET
    @Path("/runtime")
    public Response getRuntimeMetrics() {
        RuntimeMetrics metrics = telemetryService.captureMetrics();
        return Response.ok(metrics).build();
    }

    /**
     * Retorna el catálogo de soluciones Red Hat, con filtro opcional por categoría.
     */
    @GET
    @Path("/catalog")
    public Response getCatalog(@QueryParam("category") String category) {
        List<RedHatSolution> solutions = (category != null && !category.isBlank())
                ? solutionCatalog.findByCategory(category)
                : solutionCatalog.findAll();
        return Response.ok(solutions).build();
    }

    /**
     * Calcula una estimación de dimensionamiento cloud-native a partir de una solicitud JSON.
     */
    @POST
    @Path("/sizing")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response calculateSizing(SizingRequest request) {
        try {
            SizingEstimate estimate = sizingCalculatorService.calculate(request);
            return Response.ok(estimate).build();
        } catch (IllegalArgumentException ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", ex.getMessage()))
                    .build();
        }
    }
}
