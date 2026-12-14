package com.library.member_service.service;

import com.library.member_service.domain.Role;
import com.library.member_service.domain.User;
import com.library.member_service.dto.AuthResponse;
import com.library.member_service.dto.LoginRequest;
import com.library.member_service.dto.RegisterRequest;
import com.library.member_service.dto.UserResponse;
import com.library.member_service.exception.BusinessRuleException;
import com.library.member_service.exception.ForbiddenException;
import com.library.member_service.exception.UnauthorizedException;
import com.library.member_service.repository.UserRepository;
import com.library.member_service.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private static final String BAD_CREDENTIALS = "Invalid email or password";

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional
    public UserResponse register(RegisterRequest req) {
        String email = User.normalizeEmail(req.email());
        if (users.existsByEmail(email)) {                                  
            throw new BusinessRuleException("Email " + email + " is already registered");
        }
        User user = new User(req.name().trim(), email, encoder.encode(req.password()), Role.MEMBER);
        return UserResponse.from(users.save(user));
    }

   
    public AuthResponse login(LoginRequest req) {
        User user = users.findByEmail(User.normalizeEmail(req.email()))
                .orElseThrow(() -> new UnauthorizedException(BAD_CREDENTIALS));
        if (!encoder.matches(req.password(), user.getPasswordHash())) {
            throw new UnauthorizedException(BAD_CREDENTIALS);             
        }
        if (!user.isActive()) {
            throw new ForbiddenException("This account is disabled");
        }
        return new AuthResponse(jwt.generate(user), "Bearer", jwt.expiresInSeconds(), UserResponse.from(user));
    }
}
