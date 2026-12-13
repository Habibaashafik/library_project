package com.library.fines_service.client;

import java.time.LocalDate;

public record LoanResponse(Long id, Long memberId, Long bookCopyId, Long bookId,
                           LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate,
                           String status, int overdueDays) { }
