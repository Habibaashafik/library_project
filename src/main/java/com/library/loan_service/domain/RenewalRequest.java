package com.library.loan_service.domain;

import com.library.loan_service.exception.BusinessRuleException;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "renewal_requests")
public class RenewalRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long loanId;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private LocalDateTime requestDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RenewalStatus status;

    private Long decisionBy;
    private LocalDateTime decisionDate;

    protected RenewalRequest() {
    }

    public RenewalRequest(Long loanId, Long memberId) {
        this.loanId = loanId;
        this.memberId = memberId;
        this.requestDate = LocalDateTime.now();
        this.status = RenewalStatus.PENDING;
    }

    public void assertPending() {
        if (status != RenewalStatus.PENDING) {
            throw new BusinessRuleException("Renewal request " + id + " is " + status
                    + "; only a PENDING request can be approved or rejected");
        }
    }

    public void approve(Long librarianId) {
        assertPending();
        status = RenewalStatus.APPROVED;
        decisionBy = librarianId;
        decisionDate = LocalDateTime.now();
    }

    public void reject(Long librarianId) {
        assertPending();
        status = RenewalStatus.REJECTED;
        decisionBy = librarianId;
        decisionDate = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getLoanId() { return loanId; }
    public Long getMemberId() { return memberId; }
    public LocalDateTime getRequestDate() { return requestDate; }
    public RenewalStatus getStatus() { return status; }
    public Long getDecisionBy() { return decisionBy; }
    public LocalDateTime getDecisionDate() { return decisionDate; }
}
