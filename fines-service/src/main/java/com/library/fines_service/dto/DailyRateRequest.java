package com.library.fines_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record DailyRateRequest(
        @NotNull(message = "dailyRate is required")
        @DecimalMin(value = "0.01", message = "dailyRate must be greater than zero")
        @Digits(integer = 8, fraction = 2, message = "dailyRate must have at most 2 decimal places")
        BigDecimal dailyRate) { }
