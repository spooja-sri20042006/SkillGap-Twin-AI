package com.skillgaptwin.ai.controller;

import com.skillgaptwin.ai.dto.ApiResponse;
import com.skillgaptwin.ai.security.AuthenticatedUserUtil;
import com.skillgaptwin.ai.service.SkillIntelligenceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class SkillIntelligenceController {

    private final SkillIntelligenceService intelligenceService;

    public SkillIntelligenceController(SkillIntelligenceService intelligenceService) {
        this.intelligenceService = intelligenceService;
    }

    @GetMapping("/skill-dependencies/{skillId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDependencies(@PathVariable Long skillId) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Dependency analysis retrieved", intelligenceService.analyzeDependencies(userId, skillId)));
    }

    @GetMapping("/hidden-skills")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getHiddenSkills() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Hidden skill suggestions retrieved", intelligenceService.detectHiddenSkills(userId)));
    }

    @GetMapping("/confidence-analysis")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getConfidenceAnalysis() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Confidence calibration completed", intelligenceService.analyzeConfidence(userId)));
    }

    @GetMapping("/skill-decay")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSkillDecay() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Skill recency analysis completed", intelligenceService.analyzeSkillDecay(userId)));
    }

    @PostMapping("/roadmap/generate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateRoadmap() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Learning roadmap generated", intelligenceService.generateRoadmap(userId)));
    }

    @GetMapping("/roadmap")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRoadmap() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Learning roadmap retrieved", intelligenceService.getLatestRoadmap(userId)));
    }

    @PutMapping("/roadmap/tasks/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateRoadmapTask(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        String status = body.getOrDefault("itemStatus", "PENDING");
        return ResponseEntity.ok(ApiResponse.ok(
                "Roadmap task updated", intelligenceService.updateRoadmapTaskStatus(userId, id, status)));
    }
}
