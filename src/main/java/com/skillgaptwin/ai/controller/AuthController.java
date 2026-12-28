package com.skillgaptwin.ai.controller;

import com.skillgaptwin.ai.dto.ApiResponse;
import com.skillgaptwin.ai.dto.request.LoginRequest;
import com.skillgaptwin.ai.dto.request.RegisterRequest;
import com.skillgaptwin.ai.dto.response.AuthResponse;
import com.skillgaptwin.ai.dto.response.UserResponse;
import com.skillgaptwin.ai.security.AuthenticatedUserUtil;
import com.skillgaptwin.ai.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse created = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Registration successful", created));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse auth = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok("Login successful", auth));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser() {
        Long userId = AuthenticatedUserUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.ok("Current user retrieved", authService.getCurrentUser(userId)));
    }
}
