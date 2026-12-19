# ==============================================================================
# Dockerfile multi-etapa optimizado para Red Hat OpenShift Local (Non-Root UID)
# Unidad Focus — Grupo Datco Chile | Quarkus (Java 21)
# ==============================================================================

# Etapa 1: Construcción del artefacto fast-jar con UBI 9 OpenJDK 21
FROM registry.access.redhat.com/ubi9/openjdk-21:latest AS build

WORKDIR /workspace

COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src

USER root
RUN chmod +x ./mvnw && chown -R 185:0 /workspace && chmod -R g+rwX /workspace
USER 185

RUN ./mvnw package -DskipTests -B

# Etapa 2: Runtime mínimo UBI 9 OpenJDK 21 compatible con OpenShift (non-root)
FROM registry.access.redhat.com/ubi9/openjdk-21-runtime:latest

WORKDIR /deployments

COPY --from=build --chown=185:0 /workspace/target/quarkus-app/ /deployments/

EXPOSE 8080

ENV JAVA_OPTS_APPEND="-Xms16m -Xmx48m -XX:+UseSerialGC -Dquarkus.http.host=0.0.0.0"

USER 185

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS_APPEND -jar /deployments/quarkus-run.jar"]
