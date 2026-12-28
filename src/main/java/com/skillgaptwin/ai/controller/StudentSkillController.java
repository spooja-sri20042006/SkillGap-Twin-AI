package com.skillgaptwin.ai.controller;

import com.skillgaptwin.ai.dto.ApiResponse;
import com.skillgaptwin.ai.dto.request.SkillEvidenceRequest;
import com.skillgaptwin.ai.dto.request.StudentSkillCreateRequest;
import com.skillgaptwin.ai.dto.request.StudentSkillUpdateRequest;
import com.skillgaptwin.ai.dto.response.PaginatedResponse;
import com.skillgaptwin.ai.dto.response.SkillEvidenceResponse;
import com.skillgaptwin.ai.dto.response.SkillProgressHistoryResponse;
import com.skillgaptwin.ai.dto.response.StudentSkillResponse;
import com.skillgaptwin.ai.dto.response.StudentSkillSummaryResponse;
import com.skillgaptwin.ai.enums.LearningStatus;
import com.skillgaptwin.ai.enums.SkillProficiency;
import com.skillgaptwin.ai.security.AuthenticatedUserUtil;
import com.skillgaptwin.ai.service.StudentSkillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student/skills")
public class StudentSkillController {

    private final StudentSkillService studentSkillService;

    public StudentSkillController(StudentSkillService studentSkillService) {
        this.studentSkillService = studentSkillService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StudentSkillResponse>> addSkill(
            @Valid @RequestBody StudentSkillCreateRequest request) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        StudentSkillResponse created = studentSkillService.addSkill(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Skill added to your profile", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PaginatedResponse<StudentSkillResponse>>> listMySkills(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) SkillProficiency proficiency,
            @RequestParam(required = false) LearningStatus learningStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "updatedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Student skills retrieved",
                studentSkillService.listMySkills(userId, query, categoryId, proficiency,
                        learningStatus, page, size, sortBy, sortDir)
        ));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<StudentSkillSummaryResponse>> getSummary() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Skill summary retrieved",
                studentSkillService.getSummary(userId)
        ));
    }

    @GetMapping("/{userSkillId}")
    public ResponseEntity<ApiResponse<StudentSkillResponse>> getMySkill(@PathVariable Long userSkillId) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Student skill retrieved",
                studentSkillService.getMySkill(userId, userSkillId)
        ));
    }

    @PutMapping("/{userSkillId}")
    public ResponseEntity<ApiResponse<StudentSkillResponse>> updateMySkill(
            @PathVariable Long userSkillId,
            @Valid @RequestBody StudentSkillUpdateRequest request) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Student skill updated",
                studentSkillService.updateMySkill(userId, userSkillId, request)
        ));
    }

    @DeleteMapping("/{userSkillId}")
    public ResponseEntity<ApiResponse<Void>> deleteMySkill(@PathVariable Long userSkillId) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        studentSkillService.deleteMySkill(userId, userSkillId);
        return ResponseEntity.ok(ApiResponse.ok("Student skill removed"));
    }

    @PostMapping("/{userSkillId}/evidence")
    public ResponseEntity<ApiResponse<SkillEvidenceResponse>> addEvidence(
            @PathVariable Long userSkillId,
            @Valid @RequestBody SkillEvidenceRequest request) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        SkillEvidenceResponse created = studentSkillService.addEvidence(userId, userSkillId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Evidence submitted (pending verification)", created));
    }

    @GetMapping("/{userSkillId}/evidence")
    public ResponseEntity<ApiResponse<List<SkillEvidenceResponse>>> listEvidence(@PathVariable Long userSkillId) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Skill evidence retrieved",
                studentSkillService.listEvidence(userId, userSkillId)
        ));
    }

    @DeleteMapping("/{userSkillId}/evidence/{evidenceId}")
    public ResponseEntity<ApiResponse<Void>> deleteEvidence(
            @PathVariable Long userSkillId,
            @PathVariable Long evidenceId) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        studentSkillService.deleteEvidence(userId, userSkillId, evidenceId);
        return ResponseEntity.ok(ApiResponse.ok("Evidence removed"));
    }

    @GetMapping("/{userSkillId}/history")
    public ResponseEntity<ApiResponse<PaginatedResponse<SkillProgressHistoryResponse>>> listHistory(
            @PathVariable Long userSkillId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Skill progress history retrieved",
                studentSkillService.listHistory(userId, userSkillId, page, size)
        ));
    }
}
