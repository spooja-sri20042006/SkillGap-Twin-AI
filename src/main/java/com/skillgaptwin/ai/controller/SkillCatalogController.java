package com.skillgaptwin.ai.controller;

import com.skillgaptwin.ai.dto.ApiResponse;
import com.skillgaptwin.ai.dto.response.PaginatedResponse;
import com.skillgaptwin.ai.dto.response.SkillCatalogResponse;
import com.skillgaptwin.ai.dto.response.SkillCategoryResponse;
import com.skillgaptwin.ai.dto.response.SkillDetailResponse;
import com.skillgaptwin.ai.enums.SkillDifficulty;
import com.skillgaptwin.ai.security.AuthenticatedUserUtil;
import com.skillgaptwin.ai.service.SkillCatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SkillCatalogController {

    private final SkillCatalogService catalogService;

    public SkillCatalogController(SkillCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/skill-categories")
    public ResponseEntity<ApiResponse<List<SkillCategoryResponse>>> listCategories() {
        return ResponseEntity.ok(ApiResponse.ok("Skill categories retrieved", catalogService.listCategories()));
    }

    @GetMapping("/skills")
    public ResponseEntity<ApiResponse<PaginatedResponse<SkillCatalogResponse>>> listSkills(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) SkillDifficulty difficulty,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Skills retrieved",
                catalogService.listSkills(userId, query, categoryId, difficulty, page, size, sortDir)
        ));
    }

    @GetMapping("/skills/search")
    public ResponseEntity<ApiResponse<PaginatedResponse<SkillCatalogResponse>>> searchSkills(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Skills retrieved",
                catalogService.listSkills(userId, query, null, null, page, size, "asc")
        ));
    }

    @GetMapping("/skills/{skillId}")
    public ResponseEntity<ApiResponse<SkillDetailResponse>> getSkillDetail(@PathVariable Long skillId) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok(
                "Skill details retrieved",
                catalogService.getSkillDetail(userId, skillId)
        ));
    }
}
