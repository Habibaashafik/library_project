package com.library.fines_service.dto;

import com.library.fines_service.entity.Fine;
import com.library.fines_service.entity.FineStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record FineResponse(Long id, Long loanId, Long memberId, Long bookId, Long bookCopyId,
                           LocalDate dueDate, LocalDate returnDate, int overdueDays,
                           BigDecimal dailyRate, BigDecimal totalAmount, FineStatus status,
                           LocalDateTime createdAt) {
    public static FineResponse from(Fine fine) {
        return new FineResponse(fine.getId(), fine.getLoanId(), fine.getMemberId(), fine.getBookId(),
                fine.getBookCopyId(), fine.getDueDate(), fine.getReturnDate(), fine.getOverdueDays(),
                fine.getDailyRate(), fine.getTotalAmount(), fine.getStatus(), fine.getCreatedAt());
    }
}
