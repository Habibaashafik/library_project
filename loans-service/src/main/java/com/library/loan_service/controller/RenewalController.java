package com.library.loan_service.controller;

import com.library.loan_service.dto.RenewalRequestResponse;
import com.library.loan_service.security.CurrentUser;
import com.library.loan_service.security.Role;
import com.library.loan_service.service.RenewalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
@Tag(name = "Renewals")
public class RenewalController {

    private final RenewalService service;

    public RenewalController(RenewalService service) {
        this.service = service;
    }

    @PostMapping("/{loanId}/renewal-requests")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Request a renewal of my ACTIVE loan; the due date does not change yet (MEMBER) - FR-LOAN-10, BR-05")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Renewal request created with status PENDING"),
            @ApiResponse(responseCode = "403", description = "Not a MEMBER, or the loan belongs to someone else"),
            @ApiResponse(responseCode = "404", description = "Loan not found"),
            @ApiResponse(responseCode = "409", description = "Loan is not ACTIVE")
    })
    public RenewalRequestResponse submit(CurrentUser user, @PathVariable("loanId") Long loanId) {
        user.requireRole(Role.MEMBER);
        return service.submit(user.id(), loanId);
    }

    @GetMapping("/renewal-requests/my")
    @Operation(summary = "List my renewal requests, newest first (MEMBER)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "My renewal requests"),
            @ApiResponse(responseCode = "403", description = "Caller is not a MEMBER")
    })
    public List<RenewalRequestResponse> mine(CurrentUser user) {
        user.requireRole(Role.MEMBER);
        return service.mine(user.id());
    }

    @GetMapping("/renewal-requests/pending")
    @Operation(summary = "List PENDING renewal requests, oldest first (LIBRARIAN) - FR-LOAN-11")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pending renewal requests"),
            @ApiResponse(responseCode = "403", description = "Caller is not a LIBRARIAN")
    })
    public List<RenewalRequestResponse> pending(CurrentUser user) {
        user.requireRole(Role.LIBRARIAN);
        return service.pending();
    }

    @PostMapping("/renewal-requests/{id}/approve")
    @Operation(summary = "Approve a renewal: the due date is extended only now (LIBRARIAN) - FR-LOAN-11/12, BR-06/07")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Request APPROVED and due date extended"),
            @ApiResponse(responseCode = "403", description = "Caller is not a LIBRARIAN"),
            @ApiResponse(responseCode = "404", description = "Renewal request or loan not found"),
            @ApiResponse(responseCode = "409", description = "Request not PENDING, or the loan is no longer ACTIVE")
    })
    public RenewalRequestResponse approve(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.LIBRARIAN);
        return service.approve(user.id(), id);
    }

    @PostMapping("/renewal-requests/{id}/reject")
    @Operation(summary = "Reject a renewal: the original due date stays (LIBRARIAN) - FR-LOAN-11, BR-06")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Request is now REJECTED"),
            @ApiResponse(responseCode = "403", description = "Caller is not a LIBRARIAN"),
            @ApiResponse(responseCode = "404", description = "Renewal request not found"),
            @ApiResponse(responseCode = "409", description = "Request is no longer PENDING")
    })
    public RenewalRequestResponse reject(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.LIBRARIAN);
        return service.reject(user.id(), id);
    }
}
