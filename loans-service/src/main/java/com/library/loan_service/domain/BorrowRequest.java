package com.library.loan_service.domain;

import com.library.loan_service.exception.BusinessRuleException;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "borrow_requests")
public class BorrowRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private Long bookCopyId;

    private Long bookId;

    @Column(nullable = false)
    private LocalDateTime requestDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BorrowRequestStatus status;

    private Long decisionBy;
    private LocalDateTime decisionDate;

    protected BorrowRequest() {
    }

    public BorrowRequest(Long memberId, Long bookCopyId, Long bookId) {
        this.memberId = memberId;
        this.bookCopyId = bookCopyId;
        this.bookId = bookId;
        this.requestDate = LocalDateTime.now();
        this.status = BorrowRequestStatus.PENDING;
    }

    public void assertPending() {
        if (status != BorrowRequestStatus.PENDING) {
            throw new BusinessRuleException("Borrow request " + id + " is " + status
                    + "; only a PENDING request can be approved, rejected or cancelled");
        }
    }

    public void approve(Long librarianId) {
        assertPending();
        status = BorrowRequestStatus.APPROVED;
        decide(librarianId);
    }

    public void reject(Long librarianId) {
        assertPending();
        status = BorrowRequestStatus.REJECTED;
        decide(librarianId);
    }

    public void cancel() {
        assertPending();
        status = BorrowRequestStatus.CANCELLED;
        decisionDate = LocalDateTime.now();
    }

    private void decide(Long librarianId) {
        decisionBy = librarianId;
        decisionDate = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getMemberId() { return memberId; }
    public Long getBookCopyId() { return bookCopyId; }
    public Long getBookId() { return bookId; }
    public LocalDateTime getRequestDate() { return requestDate; }
    public BorrowRequestStatus getStatus() { return status; }
    public Long getDecisionBy() { return decisionBy; }
    public LocalDateTime getDecisionDate() { return decisionDate; }
}
