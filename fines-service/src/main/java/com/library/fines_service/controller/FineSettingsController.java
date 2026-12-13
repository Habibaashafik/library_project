package com.library.fines_service.controller;

import com.library.fines_service.dto.DailyRateRequest;
import com.library.fines_service.dto.DailyRateResponse;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fines/settings")
@Tag(name = "Fine settings", description = "The daily fine rate set by the Admin")
@SecurityRequirement(name = "bearer-jwt")
public class FineSettingsController {
    private final FineService service;

    public FineSettingsController(FineService service) { this.service = service; }

    @GetMapping("/daily-rate")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get the current daily fine rate (any logged-in user)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Current rate"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    })
    public DailyRateResponse get() { return service.getDailyRate(); }

    @PutMapping("/daily-rate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Set the daily fine rate; applies to fines created afterwards (ADMIN) - FR-FIN-03")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            examples = @ExampleObject(name = "valid request", value = "{\"dailyRate\": 7.50}")))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rate updated"),
            @ApiResponse(responseCode = "400", description = "dailyRate missing, not positive or has more than 2 decimals"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Caller is not an ADMIN")
    })
    public DailyRateResponse update(@Valid @RequestBody DailyRateRequest body,
                                    @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.updateDailyRate(body.dailyRate(), FineController.userId(jwt));
    }
}
