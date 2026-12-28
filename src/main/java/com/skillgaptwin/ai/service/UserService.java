package com.skillgaptwin.ai.service;

import com.skillgaptwin.ai.dto.request.ChangePasswordRequest;
import com.skillgaptwin.ai.dto.request.UpdateProfileRequest;
import com.skillgaptwin.ai.dto.response.ProfileResponse;
import com.skillgaptwin.ai.entity.User;
import com.skillgaptwin.ai.entity.UserProfile;
import com.skillgaptwin.ai.exception.BadRequestException;
import com.skillgaptwin.ai.exception.ResourceNotFoundException;
import com.skillgaptwin.ai.repository.UserProfileRepository;
import com.skillgaptwin.ai.repository.UserRepository;
import com.skillgaptwin.ai.validation.PasswordPolicyValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public UserService(UserRepository userRepository,
                       UserProfileRepository userProfileRepository,
                       PasswordEncoder passwordEncoder,
                       AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getMyProfile(Long userId) {
        User user = findUserOrThrow(userId);
        UserProfile profile = userProfileRepository.findByUserId(userId).orElse(null);
        return ProfileResponse.fromEntities(user, profile);
    }

    @Transactional
    public ProfileResponse updateMyProfile(Long userId, UpdateProfileRequest request) {
        User user = findUserOrThrow(userId);
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    UserProfile created = new UserProfile();
                    created.setUser(user);
                    return created;
                });

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
            userRepository.save(user);
        }

        profile.setCollegeName(trimToNull(request.getCollegeName()));
        profile.setDegree(trimToNull(request.getDegree()));
        profile.setDepartment(trimToNull(request.getDepartment()));
        profile.setGraduationYear(request.getGraduationYear());
        profile.setCurrentSemester(request.getCurrentSemester());
        profile.setCareerGoal(trimToNull(request.getCareerGoal()));
        profile.setWeeklyLearningHours(request.getWeeklyLearningHours());

        UserProfile savedProfile = userProfileRepository.save(profile);

        auditLogService.record(user, "PROFILE_UPDATED", "UserProfile", savedProfile.getId(),
                "User updated personal profile fields");

        return ProfileResponse.fromEntities(user, savedProfile);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = findUserOrThrow(userId);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }

        PasswordPolicyValidator.validateOrThrow(request.getNewPassword());
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new BadRequestException("New password and confirmation do not match");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new BadRequestException("New password must be different from current password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        // Invalidates all previously issued JWTs immediately.
        user.incrementTokenVersion();
        userRepository.save(user);

        auditLogService.record(user, "PASSWORD_CHANGED", "User", user.getId(),
                "User password changed and token version incremented");
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
