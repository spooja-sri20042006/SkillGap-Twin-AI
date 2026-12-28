package com.skillgaptwin.ai.controller;

import com.skillgaptwin.ai.dto.ApiResponse;
import com.skillgaptwin.ai.dto.request.TargetRoleRequest;
import com.skillgaptwin.ai.security.AuthenticatedUserUtil;
import com.skillgaptwin.ai.service.CareerRoleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CareerRoleController {

    private final CareerRoleService careerRoleService;

    public CareerRoleController(CareerRoleService careerRoleService) {
        this.careerRoleService = careerRoleService;
    }

    @GetMapping("/career-roles")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> listRoles(
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(ApiResponse.ok("Career roles retrieved", careerRoleService.listActiveRoles(query)));
    }

    @GetMapping("/career-roles/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRoleDetail(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Career role details retrieved", careerRoleService.getRoleDetail(id)));
    }

    @GetMapping("/career-roles/{id}/skills")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getRoleSkills(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Career role skills retrieved", careerRoleService.getRoleSkills(id)));
    }

    @PostMapping("/student/target-role")
    public ResponseEntity<ApiResponse<Map<String, Object>>> selectTargetRole(
            @Valid @RequestBody TargetRoleRequest request) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Target role saved", careerRoleService.setTargetRole(userId, request)));
    }

    @PutMapping("/student/target-role")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateTargetRole(
            @Valid @RequestBody TargetRoleRequest request) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Target role updated", careerRoleService.setTargetRole(userId, request)));
    }

    @GetMapping("/student/target-role")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTargetRole() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Target role retrieved", careerRoleService.getTargetRole(userId)));
    }
}
