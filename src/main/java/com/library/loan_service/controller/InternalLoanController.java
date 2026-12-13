
package com.library.loan_service.controller;

import com.library.loan_service.dto.LoanResponse;
import com.library.loan_service.exception.UnauthorizedException;
import com.library.loan_service.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/internal/loans")
@Tag(name = "Internal (used by Fines Service, not through the Gateway)")
public class InternalLoanController {

    private final LoanService service;
    private final byte[] expectedKey;

    public InternalLoanController(LoanService service,
                                  @Value("${security.internal.api-key}") String apiKey) {
        this.service = service;
        this.expectedKey = apiKey.getBytes(StandardCharsets.UTF_8);
    }

    @GetMapping("/overdue")
    @Operation(summary = "Loans past their due date that are not yet returned (X-Internal-Service-Key)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Overdue loans"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid internal service key")
    })
    public List<LoanResponse> overdue(
            @RequestHeader(name = "X-Internal-Service-Key", required = false) String suppliedKey) {
        verifyInternalKey(suppliedKey);
        return service.overdue();
    }

    @GetMapping("/{loanId}")
    @Operation(summary = "Get one loan; used by Fines Service to calculate a fine (X-Internal-Service-Key)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Loan found"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid internal service key"),
            @ApiResponse(responseCode = "404", description = "Loan not found")
    })
    public LoanResponse get(@PathVariable("loanId") Long loanId,
            @RequestHeader(name = "X-Internal-Service-Key", required = false) String suppliedKey) {
        verifyInternalKey(suppliedKey);
        return service.get(loanId);
    }

    private void verifyInternalKey(String suppliedKey) {
        if (suppliedKey == null
                || !MessageDigest.isEqual(expectedKey, suppliedKey.getBytes(StandardCharsets.UTF_8))) {
            throw new UnauthorizedException("Invalid internal service key");
        }
    }
}
