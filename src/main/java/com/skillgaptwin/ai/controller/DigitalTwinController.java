package com.skillgaptwin.ai.controller;

import com.skillgaptwin.ai.dto.ApiResponse;
import com.skillgaptwin.ai.dto.request.WhatIfSimulationRequest;
import com.skillgaptwin.ai.security.AuthenticatedUserUtil;
import com.skillgaptwin.ai.service.DigitalTwinService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class DigitalTwinController {

    private final DigitalTwinService digitalTwinService;

    public DigitalTwinController(DigitalTwinService digitalTwinService) {
        this.digitalTwinService = digitalTwinService;
    }

    @GetMapping("/digital-twin/current")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentTwin() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Current digital twin retrieved", digitalTwinService.getCurrentTwin(userId)));
    }

    @GetMapping("/digital-twin/target")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTargetTwin() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Target digital twin retrieved", digitalTwinService.getTargetTwin(userId)));
    }

    @GetMapping("/skill-gap")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSkillGap() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Skill gap analysis completed", digitalTwinService.analyzeSkillGap(userId)));
    }

    @GetMapping("/readiness")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getReadiness() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Career readiness calculated", digitalTwinService.getReadiness(userId)));
    }

    @PostMapping("/simulations/what-if")
    public ResponseEntity<ApiResponse<Map<String, Object>>> simulateWhatIf(
            @Valid @RequestBody WhatIfSimulationRequest request) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Simulation completed", digitalTwinService.simulateWhatIf(userId, request)));
    }
}
