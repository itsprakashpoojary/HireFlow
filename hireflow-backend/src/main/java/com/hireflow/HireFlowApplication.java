package com.hireflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the HireFlow Spring Boot application.
 *
 * Bootstraps the embedded Tomcat server, scans this package (and below)
 * for controllers/services/repositories, and wires them via Spring DI.
 */
@SpringBootApplication
public class HireFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(HireFlowApplication.class, args);
    }
}
