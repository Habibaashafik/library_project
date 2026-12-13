package com.library.fines_service.controller;

import com.library.fines_service.dto.FineResponse;
import com.library.fines_service.service.FineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Private service-to-service endpoint. Loan Service calls this after return confirmation. Not routed by the Gateway. */
@RestController
@RequestMapping("/internal/fines")
@Tag(name = "Internal (used by Loan Service, not through the Gateway)")
public class InternalFineController {
    private final FineService service;
    private final byte[] expectedKey;

    public InternalFineController(FineService service,
            @Value("${security.internal.api-key}") String apiKey) {
        this.service = service;
        this.expectedKey = apiKey.getBytes(StandardCharsets.UTF_8);
    }

    @PostMapping("/loans/{loanId}/calculate")
    @Operation(summary = "Calculate (or return the existing) fine for a returned late loan (X-Internal-Service-Key) - FR-FIN-01/02")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fine created, or the existing fine for this loan"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid internal service key"),
            @ApiResponse(responseCode = "404", description = "Loan not found"),
            @ApiResponse(responseCode = "409", description = "Loan not returned yet, or it was returned on time"),
            @ApiResponse(responseCode = "503", description = "Loan Service unavailable")
    })
    public FineResponse calculate(@PathVariable("loanId") Long loanId,
            @RequestHeader(name = "X-Internal-Service-Key", required = false) String suppliedKey) {
        if (suppliedKey == null || !MessageDigest.isEqual(expectedKey, suppliedKey.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid internal service key");
        }
        return service.generateForReturnedLoan(loanId);
    }
}
