package com.skillgaptwin.ai.service;

import com.skillgaptwin.ai.entity.User;
import com.skillgaptwin.ai.entity.UserSkill;
import com.skillgaptwin.ai.exception.ResourceNotFoundException;
import com.skillgaptwin.ai.repository.StudentTargetRoleRepository;
import com.skillgaptwin.ai.repository.UserRepository;
import com.skillgaptwin.ai.repository.UserSkillRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Phase 25: Generates downloadable student career PDF report using Apache PDFBox 3.0.3.
 */
@Service
public class PdfReportService {

    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;
    private final StudentTargetRoleRepository targetRoleRepository;
    private final DigitalTwinService digitalTwinService;

    public PdfReportService(UserRepository userRepository,
                            UserSkillRepository userSkillRepository,
                            StudentTargetRoleRepository targetRoleRepository,
                            DigitalTwinService digitalTwinService) {
        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
        this.targetRoleRepository = targetRoleRepository;
        this.digitalTwinService = digitalTwinService;
    }

    @Transactional(readOnly = true)
    public byte[] generateCareerReportPdf(Long userId) throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<UserSkill> skills = userSkillRepository.findByUserId(userId);
        String targetRoleName = targetRoleRepository.findByUserIdWithRole(userId)
                .map(t -> t.getCareerRole().getName())
                .orElse("Not Selected");

        String readinessText = "Select a target role to calculate readiness.";
        if (targetRoleRepository.findByUserIdWithRole(userId).isPresent()) {
            Map<String, Object> analysis = digitalTwinService.analyzeSkillGap(userId);
            readinessText = analysis.get("readinessPercentage") + "% (deterministic weighted estimate)";
        }

        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
                PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

                cs.beginText();
                cs.setFont(bold, 18);
                cs.newLineAtOffset(50, 740);
                cs.showText("SkillGap Twin AI — Career Readiness Report");

                cs.setFont(regular, 11);
                cs.newLineAtOffset(0, -28);
                cs.showText("Student: " + sanitize(user.getFullName()));
                cs.newLineAtOffset(0, -18);
                cs.showText("Email: " + sanitize(user.getEmail()));
                cs.newLineAtOffset(0, -18);
                cs.showText("Target Role: " + sanitize(targetRoleName));
                cs.newLineAtOffset(0, -18);
                cs.showText("Estimated Readiness: " + sanitize(readinessText));
                cs.newLineAtOffset(0, -18);
                cs.showText("Generated Date: " + LocalDate.now());

                cs.setFont(bold, 13);
                cs.newLineAtOffset(0, -32);
                cs.showText("Recorded Skills (" + skills.size() + ")");

                cs.setFont(regular, 10);
                int maxLines = Math.min(skills.size(), 22);
                for (int i = 0; i < maxLines; i++) {
                    UserSkill us = skills.get(i);
                    String line = String.format("- %s | Self: %s | Confidence: %s%% | Verified: %s",
                            us.getSkill().getName(),
                            us.getProficiency() != null ? us.getProficiency().name() : "-",
                            us.getConfidenceScore() != null ? us.getConfidenceScore() : "0",
                            us.getVerifiedScore() != null ? us.getVerifiedScore() + "%" : "Pending");
                    cs.newLineAtOffset(0, -16);
                    cs.showText(sanitize(line));
                }

                cs.newLineAtOffset(0, -32);
                cs.setFont(regular, 9);
                cs.showText("Disclaimer: Rule-based decision-support report. Estimated scores do not guarantee job selection.");
                cs.endText();
            }

            doc.save(out);
            return out.toByteArray();
        }
    }

    private String sanitize(String input) {
        if (input == null) return "";
        return input.replaceAll("[^\\x20-\\x7E]", " ");
    }
}
