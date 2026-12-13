package com.library.loan_service.domain;

import com.library.loan_service.exception.BusinessRuleException;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private Long bookCopyId;

    private Long bookId;
    private Long borrowRequestId;

    @Column(nullable = false)
    private LocalDate borrowDate;

    @Column(nullable = false)
    private LocalDate dueDate;

    private LocalDate returnDate;
    private Long returnConfirmedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoanStatus status;

    protected Loan() {
    }

    public Loan(Long memberId, Long bookCopyId, Long bookId, Long borrowRequestId,
                LocalDate borrowDate, LocalDate dueDate) {
        this.memberId = memberId;
        this.bookCopyId = bookCopyId;
        this.bookId = bookId;
        this.borrowRequestId = borrowRequestId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.status = LoanStatus.ACTIVE;
    }

    
    public void assertActive() {
        if (status != LoanStatus.ACTIVE) {
            throw new BusinessRuleException("Loan " + id + " is " + status + "; the operation requires an ACTIVE loan");
        }
    }

    
    public void renew(int days) {
        assertActive();
        dueDate = dueDate.plusDays(days);
    }

    public void requestReturn() {
        assertActive();
        status = LoanStatus.RETURN_REQUESTED;
    }

    public void assertReturnable() {
        if (status == LoanStatus.RETURNED) {
            throw new BusinessRuleException("Loan " + id + " is already RETURNED");
        }
    }

    public void confirmReturn(Long librarianId, LocalDate today) {
        assertReturnable();
        status = LoanStatus.RETURNED;
        returnDate = today;
        returnConfirmedBy = librarianId;
    }

   
    public int overdueDays(LocalDate today) {
        LocalDate end = returnDate != null ? returnDate : today;
        return (int) Math.max(0, ChronoUnit.DAYS.between(dueDate, end));
    }

    public Long getId() { return id; }
    public Long getMemberId() { return memberId; }
    public Long getBookCopyId() { return bookCopyId; }
    public Long getBookId() { return bookId; }
    public Long getBorrowRequestId() { return borrowRequestId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public Long getReturnConfirmedBy() { return returnConfirmedBy; }
    public LoanStatus getStatus() { return status; }
}
