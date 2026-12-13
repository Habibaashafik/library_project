
package com.library.loan_service.controller;

import com.library.loan_service.domain.LoanStatus;
import com.library.loan_service.dto.LoanResponse;
import com.library.loan_service.security.CurrentUser;
import com.library.loan_service.security.Role;
import com.library.loan_service.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
@Tag(name = "Loans and Returns")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @GetMapping("/my")
    @Operation(summary = "My current loans and history, optional ?status=ACTIVE|RETURN_REQUESTED|RETURNED (MEMBER) - FR-LOAN-07")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "My loans, newest first"),
            @ApiResponse(responseCode = "400", description = "Invalid status value"),
            @ApiResponse(responseCode = "403", description = "Caller is not a MEMBER")
    })
    public List<LoanResponse> mine(CurrentUser user,
                                   @RequestParam(value = "status", required = false) LoanStatus status) {
        user.requireRole(Role.MEMBER);
        return service.myLoans(user.id(), status);
    }

    @GetMapping("/active")
    @Operation(summary = "All ACTIVE loans, earliest due date first (LIBRARIAN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Active loans"),
            @ApiResponse(responseCode = "403", description = "Caller is not a LIBRARIAN")
    })
    public List<LoanResponse> active(CurrentUser user) {
        user.requireRole(Role.LIBRARIAN);
        return service.activeLoans();
    }

    @GetMapping("/return-requests")
    @Operation(summary = "Loans whose return was requested by the member (LIBRARIAN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Loans in status RETURN_REQUESTED"),
            @ApiResponse(responseCode = "403", description = "Caller is not a LIBRARIAN")
    })
    public List<LoanResponse> returnRequests(CurrentUser user) {
        user.requireRole(Role.LIBRARIAN);
        return service.returnRequests();
    }

    @PostMapping("/{loanId}/return-request")
    @Operation(summary = "Request the return of my ACTIVE loan (MEMBER) - FR-LOAN-08, BR-08")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Loan is now RETURN_REQUESTED"),
            @ApiResponse(responseCode = "403", description = "Not a MEMBER, or the loan belongs to someone else"),
            @ApiResponse(responseCode = "404", description = "Loan not found"),
            @ApiResponse(responseCode = "409", description = "Loan is not ACTIVE")
    })
    public LoanResponse requestReturn(CurrentUser user, @PathVariable("loanId") Long loanId) {
        user.requireRole(Role.MEMBER);
        return service.requestReturn(user.id(), loanId);
    }

    @PostMapping("/{loanId}/confirm-return")
    @Operation(summary = "Confirm the physical return: loan becomes RETURNED, copy AVAILABLE, late returns trigger a fine (LIBRARIAN) - FR-LOAN-09, BR-08/09")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Loan is now RETURNED"),
            @ApiResponse(responseCode = "403", description = "Caller is not a LIBRARIAN"),
            @ApiResponse(responseCode = "404", description = "Loan or book copy not found"),
            @ApiResponse(responseCode = "409", description = "Loan is already RETURNED"),
            @ApiResponse(responseCode = "503", description = "Book Service unavailable")
    })
    public LoanResponse confirmReturn(CurrentUser user, @PathVariable("loanId") Long loanId) {
        user.requireRole(Role.LIBRARIAN);
        return service.confirmReturn(user.id(), loanId);
    }
}
