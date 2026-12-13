package com.library.loan_service.controller;

import com.library.loan_service.dto.BorrowRequestResponse;
import com.library.loan_service.dto.CreateBorrowRequest;
import com.library.loan_service.dto.LoanResponse;
import com.library.loan_service.security.CurrentUser;
import com.library.loan_service.security.Role;
import com.library.loan_service.service.BorrowRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans/borrow-requests")
@Tag(name = "Borrow Requests")
public class BorrowRequestController {

    private final BorrowRequestService service;

    public BorrowRequestController(BorrowRequestService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Submit a borrow request for an available copy (MEMBER) - FR-LOAN-01, BR-01")
    @RequestBody(content = @Content(examples = @ExampleObject(name = "valid request", value = "{\"bookCopyId\": 3}")))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Request created with status PENDING"),
            @ApiResponse(responseCode = "400", description = "bookCopyId missing"),
            @ApiResponse(responseCode = "403", description = "Caller is not a MEMBER"),
            @ApiResponse(responseCode = "404", description = "Book copy not found"),
            @ApiResponse(responseCode = "409", description = "Copy is not available"),
            @ApiResponse(responseCode = "503", description = "Book Service unavailable")
    })
    public BorrowRequestResponse submit(CurrentUser user,
                                        @Valid @org.springframework.web.bind.annotation.RequestBody CreateBorrowRequest body) {
        user.requireRole(Role.MEMBER);
        return service.submit(user.id(), body.bookCopyId());
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel your own request while it is PENDING (MEMBER) - FR-LOAN-02, BR-02")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Request is now CANCELLED"),
            @ApiResponse(responseCode = "403", description = "Not a MEMBER, or the request belongs to someone else"),
            @ApiResponse(responseCode = "404", description = "Request not found"),
            @ApiResponse(responseCode = "409", description = "Request is no longer PENDING")
    })
    public BorrowRequestResponse cancel(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.MEMBER);
        return service.cancel(user.id(), id);
    }

    @GetMapping("/my")
    @Operation(summary = "List my borrow requests, newest first (MEMBER)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "My requests"),
            @ApiResponse(responseCode = "403", description = "Caller is not a MEMBER")
    })
    public List<BorrowRequestResponse> mine(CurrentUser user) {
        user.requireRole(Role.MEMBER);
        return service.mine(user.id());
    }

    @GetMapping("/pending")
    @Operation(summary = "List PENDING requests, oldest first (LIBRARIAN) - FR-LOAN-03")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pending requests"),
            @ApiResponse(responseCode = "403", description = "Caller is not a LIBRARIAN")
    })
    public List<BorrowRequestResponse> pending(CurrentUser user) {
        user.requireRole(Role.LIBRARIAN);
        return service.pending();
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve a PENDING request: creates the loan and marks the copy BORROWED (LIBRARIAN) - FR-LOAN-04..06, BR-02..04")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Loan created (status ACTIVE)"),
            @ApiResponse(responseCode = "403", description = "Caller is not a LIBRARIAN"),
            @ApiResponse(responseCode = "404", description = "Request or copy not found"),
            @ApiResponse(responseCode = "409", description = "Request not PENDING, or the copy is no longer available"),
            @ApiResponse(responseCode = "503", description = "Book Service unavailable")
    })
    public LoanResponse approve(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.LIBRARIAN);
        return service.approve(user.id(), id);
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject a PENDING request; no loan is created (LIBRARIAN) - FR-LOAN-04, BR-02")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Request is now REJECTED"),
            @ApiResponse(responseCode = "403", description = "Caller is not a LIBRARIAN"),
            @ApiResponse(responseCode = "404", description = "Request not found"),
            @ApiResponse(responseCode = "409", description = "Request is no longer PENDING")
    })
    public BorrowRequestResponse reject(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.LIBRARIAN);
        return service.reject(user.id(), id);
    }
}