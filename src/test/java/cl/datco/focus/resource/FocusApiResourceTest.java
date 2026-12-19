package cl.datco.focus.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de integración REST con {@link QuarkusTest} y RestAssured sobre {@link FocusApiResource}
 * y la sonda de readiness de OpenShift ({@code /q/health/ready}).
 */
@QuarkusTest
class FocusApiResourceTest {

    @Test
    void getRuntime_shouldReturn200WithQuarkusTelemetry() {
        given()
                .when().get("/api/v1/runtime")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("runtimeName", equalTo("Quarkus Cloud-Native (Java 21)"))
                .body("version", equalTo("1.0.0"))
                .body("podHostname", notNullValue())
                .body("usedMemoryMb", greaterThanOrEqualTo(0))
                .body("maxMemoryMb", greaterThan(0))
                .body("uptimeMs", greaterThanOrEqualTo(0))
                .body("withinMemoryBudget", notNullValue());
    }

    @Test
    void getCatalog_shouldReturn4RedHatSolutionsAndSupportCategoryFilter() {
        given()
                .when().get("/api/v1/catalog")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", hasSize(4));

        given()
                .queryParam("category", "Kubernetes")
                .when().get("/api/v1/catalog")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", hasSize(1))
                .body("[0].name", equalTo("OpenShift Container Platform"));
    }

    @Test
    void postSizing_shouldReturn200WithSizingEstimate_whenRequestIsValid() {
        String payload = """
                {
                  "clientName": "Grupo Datco Chile",
                  "microservicesCount": 16,
                  "requiresHighAvailability": true,
                  "legacyJavaMigration": true
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when().post("/api/v1/sizing")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("clientName", equalTo("Grupo Datco Chile"))
                .body("recommendedTier", equalTo("Growth Enterprise HA"))
                .body("estimatedWorkerNodes", equalTo(5))
                .body("estimatedRamSavingsPercent", equalTo(70))
                .body("recommendations", hasSize(greaterThan(0)));

        String starterPayload = """
                {
                  "clientName": "Pyme Cloud",
                  "microservicesCount": 5,
                  "requiresHighAvailability": false,
                  "legacyJavaMigration": false
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(starterPayload)
                .when().post("/api/v1/sizing")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("recommendedTier", equalTo("Starter Cloud-Native"))
                .body("estimatedWorkerNodes", equalTo(2))
                .body("estimatedRamSavingsPercent", equalTo(35));

        String enterprisePayload = """
                {
                  "clientName": "Corporacion Austral",
                  "microservicesCount": 36,
                  "requiresHighAvailability": true,
                  "legacyJavaMigration": true
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(enterprisePayload)
                .when().post("/api/v1/sizing")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("recommendedTier", equalTo("Mission-Critical HA Scale"))
                .body("estimatedWorkerNodes", equalTo(8))
                .body("estimatedRamSavingsPercent", equalTo(70));
    }

    @Test
    void postSizing_shouldReturn400WithErrorJson_whenRequestIsInvalid() {
        String invalidPayload = """
                {
                  "clientName": "",
                  "microservicesCount": 0,
                  "requiresHighAvailability": false,
                  "legacyJavaMigration": false
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(invalidPayload)
                .when().post("/api/v1/sizing")
                .then()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("error", notNullValue());
    }

    @Test
    void getHealthReady_shouldReturn200Up() {
        given()
                .when().get("/q/health/ready")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("status", equalTo("UP"));
    }
}
