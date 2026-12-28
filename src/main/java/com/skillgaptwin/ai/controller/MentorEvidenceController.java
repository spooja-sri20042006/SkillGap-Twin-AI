package com.skillgaptwin.ai.controller;

import com.skillgaptwin.ai.dto.ApiResponse;
import com.skillgaptwin.ai.security.AuthenticatedUserUtil;
import com.skillgaptwin.ai.service.CareerToolsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Protected by SecurityConfig: /api/mentor/** requires MENTOR or ADMIN role.
 */
@RestController
@RequestMapping("/api/mentor/evidence")
public class MentorEvidenceController {

    private final CareerToolsService toolsService;

    public MentorEvidenceController(CareerToolsService toolsService) {
        this.toolsService = toolsService;
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> listPending() {
        return ResponseEntity.ok(ApiResponse.ok("Pending evidence retrieved", toolsService.listPendingEvidence()));
    }

    @PutMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<Map<String, Object>>> verify(
            @PathVariable Long id, @RequestBody Map<String, String> body) {
        Long reviewerId = AuthenticatedUserUtil.getCurrentUserId();
        String status = body.getOrDefault("status", "NEEDS_REVISION");
        String remarks = body.get("remarks");
        return ResponseEntity.ok(ApiResponse.ok("Evidence reviewed", toolsService.verifyEvidence(reviewerId, id, status, remarks)));
    }
}
