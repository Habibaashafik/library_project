package com.library.member_service.controller;

import com.library.member_service.dto.AuthResponse;
import com.library.member_service.dto.LoginRequest;
import com.library.member_service.dto.RegisterRequest;
import com.library.member_service.dto.UserResponse;
import com.library.member_service.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Public endpoints: register and log in")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new account; it is always a MEMBER (public) - FR-MEM-01")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(
            name = "valid request",
            value = "{\"name\":\"Sara Ali\",\"email\":\"sara@mail.com\",\"password\":\"Passw0rd!\"}")))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account created with role MEMBER"),
            @ApiResponse(responseCode = "400", description = "Validation failed (name, email format, password 8-72 chars)"),
            @ApiResponse(responseCode = "409", description = "Email already registered")
    })
    public UserResponse register(@Valid @org.springframework.web.bind.annotation.RequestBody RegisterRequest body) {
        return service.register(body);
    }

    @PostMapping("/login")
    @Operation(summary = "Log in and receive a JWT access token (public) - FR-MEM-02, FR-MEM-03")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(
            name = "seeded member", value = "{\"email\":\"member@library.com\",\"password\":\"Member@123\"}")))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token issued: send it as 'Authorization: Bearer <token>'"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Invalid email or password"),
            @ApiResponse(responseCode = "403", description = "The account is disabled")
    })
    public AuthResponse login(@Valid @org.springframework.web.bind.annotation.RequestBody LoginRequest body) {
        return service.login(body);
    }
}
