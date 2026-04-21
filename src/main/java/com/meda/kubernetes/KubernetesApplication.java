package com.meda.kubernetes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * ===============================================================
 * KubernetesApplication.java
 * ===============================================================
 * The single entry point of the Spring Boot application.
 *
 * DevOps perspective:
 *   - `java -jar app.jar` ultimately calls `main` in this class.
 *   - @SpringBootApplication turns on auto-configuration, so
 *     everything in src/main/java under this package (or sub-
 *     packages) is scanned and wired automatically. That is why
 *     the controllers we add below are discovered without us
 *     registering them anywhere.
 *   - When you see a container restart in Kubernetes, it is THIS
 *     main method being invoked again inside a fresh JVM.
 * ===============================================================
 */
@SpringBootApplication
public class KubernetesApplication {

    public static void main(String[] args) {
        SpringApplication.run(KubernetesApplication.class, args);
    }
}
