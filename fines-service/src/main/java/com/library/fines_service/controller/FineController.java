package com.library.fines_service.controller;

import com.library.fines_service.dto.FineResponse;
import com.library.fines_service.dto.PaymentResponse;
import com.library.fines_service.dto.RecordPaymentRequest;
import com.library.fines_service.service.FineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/fines")
@Tag(name = "Fines", description = "Fine retrieval and manual (cash) payment recording")
@SecurityRequirement(name = "bearer-jwt")
public class FineController {
    private final FineService service;

    public FineController(FineService service) { this.service = service; }

    /** The user id is the JWT subject (Member Service puts the user id in "sub"). */
    public static Long userId(Jwt jwt) {
        try {
            return Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException | NullPointerException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token subject must be the numeric user id");
        }
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Get all fines (ADMIN, LIBRARIAN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "All fines"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Role not allowed")
    })
    public List<FineResponse> getAll() { return service.getAll(); }

    @GetMapping("/unpaid")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Get all UNPAID fines (ADMIN, LIBRARIAN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Unpaid fines, newest first"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Role not allowed")
    })
    public List<FineResponse> getUnpaid() { return service.getUnpaid(); }

    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN') or (hasRole('MEMBER') and authentication.tokenAttributes['memberId'] == #memberId)")
    @Operation(summary = "Get the fines of a member; a MEMBER can only read their own - FR-FIN-04")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fines of the member, newest first"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "A MEMBER asked for someone else's fines")
    })
    public List<FineResponse> getByMember(@PathVariable("memberId") Long memberId) {
        return service.getByMember(memberId);
    }

    @GetMapping("/payments")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Payment history, newest first (ADMIN, LIBRARIAN) - FR-FIN-09")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "All recorded payments"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Role not allowed")
    })
    public List<PaymentResponse> paymentHistory() { return service.paymentHistory(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Get a fine by its id (ADMIN, LIBRARIAN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fine found"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Role not allowed"),
            @ApiResponse(responseCode = "404", description = "Fine not found")
    })
    public FineResponse getById(@PathVariable("id") Long id) { return service.getById(id); }

    @PostMapping("/{id}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('LIBRARIAN')")
    @Operation(summary = "Record the cash payment received for a fine: it becomes PAID (LIBRARIAN) - FR-FIN-05..08, BR-11/12")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            examples = @ExampleObject(name = "valid request", value = "{\"amount\": 15.00}")))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Payment stored and fine marked PAID"),
            @ApiResponse(responseCode = "400", description = "amount missing, not positive or has more than 2 decimals"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Caller is not a LIBRARIAN"),
            @ApiResponse(responseCode = "404", description = "Fine not found"),
            @ApiResponse(responseCode = "409", description = "Fine already paid, or amount differs from the full fine")
    })
    public PaymentResponse recordPayment(@PathVariable("id") Long id,
                                         @Valid @RequestBody RecordPaymentRequest body,
                                         @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.recordPayment(id, body.amount(), userId(jwt));
    }
}
