package com.library.member_service.controller;

import com.library.member_service.domain.Role;
import com.library.member_service.dto.CreateUserRequest;
import com.library.member_service.dto.UpdateUserRequest;
import com.library.member_service.dto.UserResponse;
import com.library.member_service.security.CurrentUser;
import com.library.member_service.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
@Tag(name = "Accounts", description = "Profile and account management (Admin manages Member and Librarian accounts)")
public class MemberController {

    private final UserService service;

    public MemberController(UserService service) {
        this.service = service;
    }

    @GetMapping("/me")
    @Operation(summary = "My own profile (any logged-in user)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile of the caller"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid identity"),
            @ApiResponse(responseCode = "404", description = "The account no longer exists")
    })
    public UserResponse me(CurrentUser user) {
        return service.getMyProfile(user.id());
    }

    @GetMapping
    @Operation(summary = "List accounts, optional ?role=MEMBER|LIBRARIAN|ADMIN (ADMIN) - FR-MEM-05")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Accounts ordered by id"),
            @ApiResponse(responseCode = "400", description = "Invalid role value"),
            @ApiResponse(responseCode = "403", description = "Caller is not an ADMIN")
    })
    public List<UserResponse> list(CurrentUser user, @RequestParam(value = "role", required = false) Role role) {
        user.requireRole(Role.ADMIN);
        return service.listUsers(role);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one account (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account found"),
            @ApiResponse(responseCode = "403", description = "Caller is not an ADMIN"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    public UserResponse get(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.ADMIN);
        return service.getUserById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a MEMBER or LIBRARIAN account (ADMIN) - FR-MEM-05")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(
            name = "new librarian",
            value = "{\"name\":\"Omar Hassan\",\"email\":\"omar@library.com\",\"password\":\"Passw0rd!\",\"role\":\"LIBRARIAN\"}")))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account created"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "403", description = "Caller is not an ADMIN"),
            @ApiResponse(responseCode = "409", description = "Email already registered, or role ADMIN requested")
    })
    public UserResponse create(CurrentUser user,
                               @Valid @org.springframework.web.bind.annotation.RequestBody CreateUserRequest body) {
        user.requireRole(Role.ADMIN);
        return service.createUser(body);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edit name, email and role of a MEMBER or LIBRARIAN; password is optional (ADMIN) - FR-MEM-05")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "403", description = "Caller is not an ADMIN"),
            @ApiResponse(responseCode = "404", description = "Account not found"),
            @ApiResponse(responseCode = "409", description = "Email taken, or the account / requested role is ADMIN")
    })
    public UserResponse update(CurrentUser user, @PathVariable("id") Long id,
                               @Valid @org.springframework.web.bind.annotation.RequestBody UpdateUserRequest body) {
        user.requireRole(Role.ADMIN);
        return service.updateUser(id, body);
    }

    @PatchMapping("/{id}/disable")
    @Operation(summary = "Disable an account: it can no longer log in (ADMIN) - FR-MEM-05")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account is now DISABLED"),
            @ApiResponse(responseCode = "403", description = "Caller is not an ADMIN"),
            @ApiResponse(responseCode = "404", description = "Account not found"),
            @ApiResponse(responseCode = "409", description = "Already disabled, or an ADMIN account")
    })
    public UserResponse disable(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.ADMIN);
        return service.disableUser(id);
    }

    @PatchMapping("/{id}/enable")
    @Operation(summary = "Enable a disabled account (ADMIN) - FR-MEM-05")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account is now ACTIVE"),
            @ApiResponse(responseCode = "403", description = "Caller is not an ADMIN"),
            @ApiResponse(responseCode = "404", description = "Account not found"),
            @ApiResponse(responseCode = "409", description = "Already active, or an ADMIN account")
    })
    public UserResponse enable(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.ADMIN);
        return service.enableUser(id);
    }
}
