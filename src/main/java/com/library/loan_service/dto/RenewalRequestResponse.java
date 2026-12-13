package com.library.loan_service.dto;

import com.library.loan_service.domain.RenewalRequest;
import com.library.loan_service.domain.RenewalStatus;
import java.time.LocalDateTime;

public record RenewalRequestResponse(Long id, Long loanId, Long memberId, LocalDateTime requestDate,
                                     RenewalStatus status, Long decisionBy, LocalDateTime decisionDate) {

    public static RenewalRequestResponse from(RenewalRequest r) {
        return new RenewalRequestResponse(r.getId(), r.getLoanId(), r.getMemberId(), r.getRequestDate(),
                r.getStatus(), r.getDecisionBy(), r.getDecisionDate());
    }
}
