# ==================================================================
# Dockerfile — recipe that builds a container image for the Todo app.
# ==================================================================
# A Docker image is a READ-ONLY filesystem snapshot plus metadata
# that says "run this command when a container starts". A container
# is a running instance of an image.
#
# This file uses a MULTI-STAGE build:
#
#   Stage 1 "build"   : big image with Maven + JDK — compiles code
#                       and produces the JAR. Thrown away at the end.
#   Stage 2 "runtime" : small image with JRE only — contains just
#                       what is needed to RUN the JAR.
#
# Why multi-stage?
#   * Smaller final image (faster pulls in k8s, less attack surface).
#   * No build tools in production = no `mvn`, no compilers shipped.
# ==================================================================


# ----- Stage 1: build --------------------------------------------------
# `AS build` names the stage so the next stage can copy from it.
FROM maven:3.9-eclipse-temurin-21 AS build

# Set a working directory inside the image. Every subsequent command
# runs relative to this path.
WORKDIR /workspace

# Copy only the POM first. If the POM did not change between builds,
# Docker will REUSE the cached dependency layer below (big speed win).
COPY pom.xml .

# Pre-download dependencies into the local Maven cache. -B = batch mode.
RUN mvn -B -q dependency:go-offline

# Now copy the source code. Only after this layer is the source
# actually compiled, so changing Java code does not re-download deps.
COPY src ./src

# Build the executable fat JAR. Skip tests here — CI should be the
# place that runs them. `finalName=app` in pom.xml produces app.jar.
RUN mvn -B -q -DskipTests package


# ----- Stage 2: runtime -------------------------------------------------
# A slim image with only a JRE. No Maven, no JDK source tooling.
FROM eclipse-temurin:21-jre-alpine AS runtime

# Security best practice: don't run as root inside the container.
# Create an unprivileged user and group, then switch to it.
RUN addgroup -S app && adduser -S app -G app
USER app

WORKDIR /app

# Copy the JAR produced in stage 1. `--from=build` picks a named
# stage rather than another image from a registry.
COPY --from=build /workspace/target/app.jar /app/app.jar

# Document which port the app listens on. EXPOSE is INFORMATIONAL
# only — it does NOT publish the port. `docker run -p` or the k8s
# Service is what actually makes the port reachable.
EXPOSE 8080

# Simple in-container healthcheck. Docker will mark the container
# unhealthy if this command keeps failing. Kubernetes ignores this
# and uses its own probes (see k8s/deployment.yaml) — but it is
# useful for docker-compose and `docker ps`.
HEALTHCHECK --interval=30s --timeout=3s --start-period=20s --retries=3 \
    CMD wget -qO- http://127.0.0.1:8080/actuator/health | grep -q '"status":"UP"' || exit 1

# ENTRYPOINT is the command that runs when the container starts.
# Using the "exec form" (JSON array) means Java becomes PID 1,
# so it receives signals directly — important for graceful shutdown
# when Kubernetes sends SIGTERM during a rolling update.
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
