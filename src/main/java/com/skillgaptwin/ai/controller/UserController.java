package com.skillgaptwin.ai.controller;

import com.skillgaptwin.ai.dto.ApiResponse;
import com.skillgaptwin.ai.dto.request.ChangePasswordRequest;
import com.skillgaptwin.ai.dto.request.UpdateProfileRequest;
import com.skillgaptwin.ai.dto.response.ProfileResponse;
import com.skillgaptwin.ai.security.AuthenticatedUserUtil;
import com.skillgaptwin.ai.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<ProfileResponse>> getMyProfile() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Profile retrieved", userService.getMyProfile(userId)));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<ProfileResponse>> updateMyProfile(
            @Valid @RequestBody UpdateProfileRequest request) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Profile updated", userService.updateMyProfile(userId, request)));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        userService.changePassword(userId, request);
        return ResponseEntity.ok(ApiResponse.ok("Password changed successfully. Please sign in again."));
    }
}
