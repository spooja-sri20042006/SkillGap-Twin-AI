package com.skillgaptwin.ai.controller;

import com.skillgaptwin.ai.dto.ApiResponse;
import com.skillgaptwin.ai.exception.BadRequestException;
import com.skillgaptwin.ai.security.AuthenticatedUserUtil;
import com.skillgaptwin.ai.service.CareerToolsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class CareerToolsController {

    private final CareerToolsService toolsService;

    public CareerToolsController(CareerToolsService toolsService) {
        this.toolsService = toolsService;
    }

    @GetMapping("/assessments")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> listAssessments() {
        return ResponseEntity.ok(ApiResponse.ok("Assessments retrieved", toolsService.listAvailableAssessments()));
    }

    @PostMapping("/assessments/{skillId}/start")
    public ResponseEntity<ApiResponse<Map<String, Object>>> startAssessment(@PathVariable Long skillId) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Assessment started", toolsService.startAssessment(userId, skillId)));
    }

    @PostMapping("/assessments/{attemptId}/submit")
    public ResponseEntity<ApiResponse<Map<String, Object>>> submitAssessment(
            @PathVariable Long attemptId, @RequestBody Map<String, String> answers) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Assessment submitted", toolsService.submitAssessment(userId, attemptId, answers)));
    }

    @GetMapping("/assessments/history")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> assessmentHistory() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Assessment history retrieved", toolsService.getAssessmentHistory(userId)));
    }

    @GetMapping("/interviews/questions")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> interviewQuestions(
            @RequestParam(required = false) Long skillId) {
        return ResponseEntity.ok(ApiResponse.ok("Interview questions retrieved", toolsService.listInterviewQuestions(skillId)));
    }

    @PostMapping("/interviews/attempts")
    public ResponseEntity<ApiResponse<Map<String, Object>>> submitInterview(@RequestBody Map<String, Object> body) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        Object rawId = body.get("questionId");
        if (rawId == null) {
            throw new BadRequestException("questionId is required");
        }
        Long questionId;
        try {
            questionId = Long.valueOf(String.valueOf(rawId));
        } catch (NumberFormatException ex) {
            throw new BadRequestException("questionId must be a valid number");
        }
        String answerText = String.valueOf(body.getOrDefault("answerText", ""));
        return ResponseEntity.ok(ApiResponse.ok("Interview attempt evaluated", toolsService.submitInterviewAttempt(userId, questionId, answerText)));
    }

    @GetMapping("/interviews/history")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> interviewHistory() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Interview history retrieved", toolsService.getInterviewHistory(userId)));
    }

    @PostMapping("/resume/analyze")
    public ResponseEntity<ApiResponse<Map<String, Object>>> analyzeResume(@RequestBody Map<String, String> body) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Resume analyzed", toolsService.analyzeResumeText(userId, body.get("resumeText"))));
    }

    @GetMapping("/resume/history")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> resumeHistory() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Resume analysis history retrieved", toolsService.getResumeHistory(userId)));
    }

    @PostMapping("/job-match/analyze")
    public ResponseEntity<ApiResponse<Map<String, Object>>> matchJob(@RequestBody Map<String, String> body) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Job description matched", toolsService.matchJobDescription(userId, body.get("jobDescription"))));
    }

    @GetMapping("/evidence")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> myEvidence() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Evidence retrieved", toolsService.listMyEvidence(userId)));
    }
}
