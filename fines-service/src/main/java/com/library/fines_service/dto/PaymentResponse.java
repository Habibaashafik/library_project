package com.library.fines_service.dto;

import com.library.fines_service.entity.FinePayment;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(Long id, Long fineId, Long loanId, Long memberId, BigDecimal amountPaid,
                              LocalDateTime paymentDate, Long recordedByLibrarianId, String method) {
    public static PaymentResponse from(FinePayment p) {
        return new PaymentResponse(p.getId(), p.getFine().getId(), p.getFine().getLoanId(),
                p.getFine().getMemberId(), p.getAmountPaid(), p.getPaymentDate(),
                p.getRecordedByLibrarianId(), p.getMethod());
    }
}
