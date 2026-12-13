package com.library.loan_service.dto;

import com.library.loan_service.domain.Loan;
import com.library.loan_service.domain.LoanStatus;
import java.time.LocalDate;

public record LoanResponse(Long id, Long memberId, Long bookCopyId, Long bookId,
                           LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate,
                           LoanStatus status, int overdueDays) {

    public static LoanResponse from(Loan l) {
        return new LoanResponse(l.getId(), l.getMemberId(), l.getBookCopyId(), l.getBookId(),
                l.getBorrowDate(), l.getDueDate(), l.getReturnDate(), l.getStatus(),
                l.overdueDays(LocalDate.now()));
    }
}
