package com.skillgaptwin.ai.dto.response;

import com.skillgaptwin.ai.entity.User;
import com.skillgaptwin.ai.enums.AccountStatus;
import com.skillgaptwin.ai.enums.UserRole;

/**
 * Safe public user representation (never exposes password hash or tokenVersion).
 */
public class UserResponse {

    private final Long id;
    private final String fullName;
    private final String email;
    private final UserRole role;
    private final AccountStatus accountStatus;

    public UserResponse(Long id, String fullName, String email, UserRole role, AccountStatus accountStatus) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.accountStatus = accountStatus;
    }

    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getAccountStatus()
        );
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }
}
