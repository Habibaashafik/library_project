package com.library.member_service.dto;

import com.library.member_service.domain.AccountStatus;
import com.library.member_service.domain.Role;
import com.library.member_service.domain.User;
import java.time.LocalDateTime;


public record UserResponse(Long id, String name, String email, Role role,
                           AccountStatus accountStatus, LocalDateTime createdAt) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(),
                u.getAccountStatus(), u.getCreatedAt());
    }
}
