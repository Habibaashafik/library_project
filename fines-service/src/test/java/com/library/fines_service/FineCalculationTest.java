package com.library.fines_service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.library.fines_service.entity.Fine;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class FineCalculationTest {
    @Test
    void totalFineIsDailyRateMultipliedByOverdueDays() {
        Fine fine = new Fine(7L, 12L, 30L, 44L,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5),
                4, new BigDecimal("5.00"));
        assertEquals(new BigDecimal("20.00"), fine.getTotalAmount());
    }
}
