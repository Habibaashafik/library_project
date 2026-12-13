
package com.library.fines_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FR-FIN-03: the daily fine rate set by the Admin. A single row (id = 1). */
@Entity
@Table(name = "library_settings")
public class LibrarySettings {
    public static final Long SINGLETON_ID = 1L;

    @Id
    private Long id = SINGLETON_ID;

    @Column(name = "daily_fine_rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyFineRate;

    @Column(name = "updated_by_admin_id")
    private Long updatedByAdminId;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public LibrarySettings() { }

    public void update(BigDecimal rate, Long adminId) {
        this.dailyFineRate = rate;
        this.updatedByAdminId = adminId;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public BigDecimal getDailyFineRate() { return dailyFineRate; }
    public Long getUpdatedByAdminId() { return updatedByAdminId; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
