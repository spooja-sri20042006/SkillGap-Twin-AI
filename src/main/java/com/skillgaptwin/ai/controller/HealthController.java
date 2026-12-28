package com.skillgaptwin.ai.controller;

import com.skillgaptwin.ai.dto.ApiResponse;
import com.skillgaptwin.ai.dto.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;

/**
 * Minimal public health check endpoint.
 * Accurately reports application and database status without exposing
 * credentials, hostnames, JDBC URLs, or stack traces.
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final DataSource dataSource;
    private final String applicationName;
    private final String aiProvider;
    private final String modelVersion;

    public HealthController(
            DataSource dataSource,
            @Value("${spring.application.name:skillgap-twin-ai}") String applicationName,
            @Value("${app.ai.provider:disabled}") String aiProvider,
            @Value("${app.ai.model-version:v1.0-deterministic}") String modelVersion) {
        this.dataSource = dataSource;
        this.applicationName = applicationName;
        this.aiProvider = aiProvider;
        this.modelVersion = modelVersion;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<HealthResponse>> checkHealth() {
        String dbStatus = checkDatabaseConnectivity();
        String overallStatus = "UP";
        String aiMode = "disabled".equalsIgnoreCase(aiProvider)
                ? "DETERMINISTIC_FALLBACK (" + modelVersion + ")"
                : "CONFIGURED_EXTERNAL (" + aiProvider + ")";

        HealthResponse health = new HealthResponse(
                applicationName,
                overallStatus,
                dbStatus,
                aiMode,
                "0.1.0-SNAPSHOT"
        );
        return ResponseEntity.ok(ApiResponse.ok("Health status retrieved", health));
    }

    private String checkDatabaseConnectivity() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(2) ? "UP" : "DOWN";
        } catch (Exception ex) {
            return "DOWN";
        }
    }
}
