package com.library.loan_service.security;

import com.library.loan_service.exception.ForbiddenException;
import java.util.Arrays;


public record CurrentUser(Long id, Role role) {

    public void requireRole(Role... allowed) {
        if (!Arrays.asList(allowed).contains(role)) {
            throw new ForbiddenException("Role " + role + " is not allowed to perform this operation");
        }
    }
}
