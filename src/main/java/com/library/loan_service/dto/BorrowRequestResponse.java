package com.library.loan_service.dto;

import com.library.loan_service.domain.BorrowRequest;
import com.library.loan_service.domain.BorrowRequestStatus;
import java.time.LocalDateTime;

public record BorrowRequestResponse(Long id, Long memberId, Long bookCopyId, Long bookId,
                                    LocalDateTime requestDate, BorrowRequestStatus status,
                                    Long decisionBy, LocalDateTime decisionDate) {

    public static BorrowRequestResponse from(BorrowRequest r) {
        return new BorrowRequestResponse(r.getId(), r.getMemberId(), r.getBookCopyId(), r.getBookId(),
                r.getRequestDate(), r.getStatus(), r.getDecisionBy(), r.getDecisionDate());
    }
}
