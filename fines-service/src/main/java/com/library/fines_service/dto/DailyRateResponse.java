
package com.library.fines_service.dto;

import com.library.fines_service.entity.LibrarySettings;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** updatedByAdminId and updatedAt are null while the configured default is still in use. */
public record DailyRateResponse(BigDecimal dailyRate, Long updatedByAdminId, LocalDateTime updatedAt) {
    public static DailyRateResponse from(LibrarySettings s) {
        return new DailyRateResponse(s.getDailyFineRate(), s.getUpdatedByAdminId(), s.getUpdatedAt());
    }
}
