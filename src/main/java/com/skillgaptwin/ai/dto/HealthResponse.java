package com.skillgaptwin.ai.dto;

/**
 * Non-sensitive health check payload returned by GET /api/health.
 */
public class HealthResponse {

    private final String application;
    private final String status;
    private final String databaseStatus;
    private final String aiEngineMode;
    private final String version;

    public HealthResponse(String application, String status, String databaseStatus,
                          String aiEngineMode, String version) {
        this.application = application;
        this.status = status;
        this.databaseStatus = databaseStatus;
        this.aiEngineMode = aiEngineMode;
        this.version = version;
    }

    public String getApplication() {
        return application;
    }

    public String getStatus() {
        return status;
    }

    public String getDatabaseStatus() {
        return databaseStatus;
    }

    public String getAiEngineMode() {
        return aiEngineMode;
    }

    public String getVersion() {
        return version;
    }
}
