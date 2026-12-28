package com.skillgaptwin.ai.controller;

import com.skillgaptwin.ai.dto.ApiResponse;
import com.skillgaptwin.ai.security.AuthenticatedUserUtil;
import com.skillgaptwin.ai.service.AdvancedFeaturesService;
import com.skillgaptwin.ai.service.PdfReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class AdvancedFeaturesController {

    private final AdvancedFeaturesService advancedService;
    private final PdfReportService pdfReportService;

    public AdvancedFeaturesController(AdvancedFeaturesService advancedService,
                                      PdfReportService pdfReportService) {
        this.advancedService = advancedService;
        this.pdfReportService = pdfReportService;
    }

    @GetMapping("/opportunities")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getOpportunities() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Opportunities ranked", advancedService.recommendOpportunities(userId)));
    }

    @PostMapping("/teams")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createTeam(@RequestBody Map<String, String> body) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Team created",
                advancedService.createTeam(userId, body.getOrDefault("name", "Study Team"), body.get("description"))));
    }

    @GetMapping("/teams/{id}/skill-analysis")
    public ResponseEntity<ApiResponse<Map<String, Object>>> analyzeTeam(@PathVariable Long id) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Team analysis completed",
                advancedService.analyzeTeamSkills(userId, id)));
    }

    @GetMapping(value = "/reports/career.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadCareerReport() throws IOException {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        byte[] pdf = pdfReportService.generateCareerReportPdf(userId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=skillgap-career-report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
