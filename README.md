# OpenShift Quarkus Demo (Demo 3 — Microservicio Cloud-Native & SOLID)

Microservicio empresarial **Cloud-Native** desarrollado en **Quarkus 3.40 LTS (Java 21)** para la Unidad Focus de **Grupo Datco Chile**, optimizado para operar en **Red Hat OpenShift Local (CRC)** con arranque ultra-rápido (`~1.07 s < 2 s`) y consumo mínimo de memoria (`~8–9 MB < 80 MB RAM`), cumpliendo el requerimiento **RF-05**.

Incluye un **Estimador de Adopción Cloud-Native**, catálogo de soluciones Red Hat, telemetría JVM en vivo, pruebas unitarias con **Mockito** y cobertura automatizada con **JaCoCo**.

---

## Arquitectura Hexagonal / Modular y Principios SOLID

```text
openshift-quarkus-demo/
├── src/main/java/cl/datco/focus/
│   ├── domain/
│   │   ├── SizingRequest.java             # Record de entrada y validación de dominio
│   │   ├── SizingEstimate.java            # Record de resultado de dimensionamiento
│   │   ├── SizingAccumulator.java         # Acumulador desacoplado para reglas OCP
│   │   ├── RuntimeMetrics.java            # Telemetría real de JVM/Pod y umbral < 80 MB
│   │   └── RedHatSolution.java            # Entidad del catálogo de soluciones Focus
│   ├── ports/                             # Interfaces segregadas (ISP)
│   │   ├── RuntimeMetricsProvider.java
│   │   ├── SolutionCatalogPort.java
│   │   └── SizingRule.java                # Contrato extensible para nuevas reglas (OCP)
│   ├── adapters/                          # Implementaciones concretas (LSP)
│   │   ├── JvmRuntimeMetricsAdapter.java
│   │   └── InMemorySolutionCatalog.java
│   ├── service/                           # Lógica de negocio (SRP + OCP + DIP vía CDI)
│   │   ├── WorkloadTierRule.java
│   │   ├── EfficiencySavingsRule.java
│   │   ├── SizingCalculatorService.java
│   │   └── RuntimeTelemetryService.java
│   └── resource/
│       └── FocusApiResource.java          # Controlador REST Jakarta (/api/v1/*)
├── src/main/resources/META-INF/resources/
│   └── index.html                         # Interfaz web corporativa de telemetría y estimador
├── src/test/java/cl/datco/focus/          # Pruebas unitarias (Mockito) e integración (@QuarkusTest)
├── Dockerfile                             # Build multi-etapa Red Hat UBI 9 OpenJDK 21 Runtime
└── .github/workflows/ci.yml               # Pipeline CI + artefacto JaCoCo
```

---

## Documentación de la API REST

| Método | Endpoint | Descripción | Respuesta esperada |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/runtime` | Telemetría en vivo (`podHostname`, `usedMemoryMb`, `uptimeMs`, `withinMemoryBudget`). | `200 OK` JSON |
| `GET` | `/api/v1/catalog` | Lista soluciones Red Hat de la Unidad Focus (soporta filtro opcional `?category=...`). | `200 OK` JSON array |
| `POST` | `/api/v1/sizing` | Calcula tier recomendado, nodos workers estimados, ahorro de RAM y recomendaciones. | `200 OK` JSON / `400 Bad Request` |
| `GET` | `/q/health/ready` | Sonda nativa SmallRye Health (*Readiness Probe*). | `200 OK` `status: UP` |
| `GET` | `/q/health/live` | Sonda nativa SmallRye Health (*Liveness Probe*). | `200 OK` `status: UP` |

**Ejemplo de consulta `POST /api/v1/sizing`:**
```bash
curl -s -X POST http://localhost:8080/api/v1/sizing \
  -H "Content-Type: application/json" \
  -d '{"clientName":"Cliente Corporativo","microservicesCount":12,"requiresHighAvailability":true,"legacyJavaMigration":true}'
```

---

## Requisitos, Ejecución Local y Cobertura JaCoCo

* **Requisitos:** JDK `21` y Maven (o el wrapper incluido `./mvnw`).

```bash
# 1. Clonar repositorio
git clone [https://github.com/SebastianOlguin30/openshift-quarkus-demo.git](https://github.com/SebastianOlguin30/openshift-quarkus-demo.git)
cd openshift-quarkus-demo

# 2. Ejecutar pruebas unitarias (Mockito + QuarkusTest) y generar reporte JaCoCo
./mvnw clean test
# Reporte HTML disponible en: target/jacoco-report/index.html

# 3. Ejecutar en modo desarrollo (live coding en http://localhost:8080)
./mvnw quarkus:dev

# 4. Empaquetar y ejecutar Fast-JAR con presupuesto de memoria acotado (< 80 MB)
./mvnw package -DskipTests
java -Xms16m -Xmx48m -XX:+UseSerialGC -jar target/quarkus-app/quarkus-run.jar
```

---

## Despliegue en Red Hat OpenShift Local (UBI 9 Multi-Etapa)

```bash
oc new-project demo-quarkus
oc new-app [https://github.com/SebastianOlguin30/openshift-quarkus-demo.git](https://github.com/SebastianOlguin30/openshift-quarkus-demo.git) \
  --strategy=docker \
  --name=openshift-quarkus-demo

oc expose service/openshift-quarkus-demo
oc set probe deployment/openshift-quarkus-demo --readiness --get-url=http://:8080/q/health/ready --initial-delay-seconds=2
oc set probe deployment/openshift-quarkus-demo --liveness --get-url=http://:8080/q/health/live --initial-delay-seconds=5
```

* **URL Local Offline:** `http://openshift-quarkus-demo-demo-quarkus.apps-crc.testing`
* **Rendimiento verificado en CRC:** Arranque en `1.073s` (`< 2s`) y uso de memoria `8 MB` (`< 80 MB`).
