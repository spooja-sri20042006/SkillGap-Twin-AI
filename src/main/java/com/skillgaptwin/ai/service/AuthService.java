package com.skillgaptwin.ai.service;

import com.skillgaptwin.ai.dto.request.LoginRequest;
import com.skillgaptwin.ai.dto.request.RegisterRequest;
import com.skillgaptwin.ai.dto.response.AuthResponse;
import com.skillgaptwin.ai.dto.response.UserResponse;
import com.skillgaptwin.ai.entity.User;
import com.skillgaptwin.ai.entity.UserProfile;
import com.skillgaptwin.ai.enums.AccountStatus;
import com.skillgaptwin.ai.enums.UserRole;
import com.skillgaptwin.ai.exception.AccountDisabledException;
import com.skillgaptwin.ai.exception.BadRequestException;
import com.skillgaptwin.ai.exception.DuplicateResourceException;
import com.skillgaptwin.ai.exception.InvalidCredentialsException;
import com.skillgaptwin.ai.exception.ResourceNotFoundException;
import com.skillgaptwin.ai.repository.UserProfileRepository;
import com.skillgaptwin.ai.repository.UserRepository;
import com.skillgaptwin.ai.validation.PasswordPolicyValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditLogService auditLogService;

    public AuthService(UserRepository userRepository,
                       UserProfileRepository userProfileRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String normalizedName = request.getFullName().trim();
        String normalizedEmail = normalizeEmail(request.getEmail());

        PasswordPolicyValidator.validateOrThrow(request.getPassword());
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Password and confirm password do not match");
        }

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        // Public registration always creates STUDENT accounts; never accept role from client.
        User user = new User(normalizedName, normalizedEmail, encodedPassword, UserRole.STUDENT);
        user.setAccountStatus(AccountStatus.ACTIVE);
        User savedUser = userRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUser(savedUser);
        userProfileRepository.save(profile);

        auditLogService.record(savedUser, "REGISTER_SUCCESS", "User", savedUser.getId(),
                "Student account registered successfully");

        return UserResponse.fromEntity(savedUser);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());

        Optional<User> optionalUser = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (optionalUser.isEmpty()) {
            auditLogService.record(null, "LOGIN_FAILURE", "User", null,
                    "Failed login attempt for unknown account");
            throw new InvalidCredentialsException("Invalid email or password");
        }

        User user = optionalUser.get();
        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            auditLogService.record(user, "LOGIN_FAILURE", "User", user.getId(),
                    "Login blocked because account is not active");
            throw new AccountDisabledException("Your account is currently disabled");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            auditLogService.record(user, "LOGIN_FAILURE", "User", user.getId(),
                    "Failed login attempt due to invalid credentials");
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String accessToken = jwtService.generateToken(user);
        auditLogService.record(user, "LOGIN_SUCCESS", "User", user.getId(),
                "User authenticated successfully");

        return new AuthResponse(
                accessToken,
                "Bearer",
                jwtService.getExpirationSeconds(),
                UserResponse.fromEntity(user)
        );
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
        return UserResponse.fromEntity(user);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
