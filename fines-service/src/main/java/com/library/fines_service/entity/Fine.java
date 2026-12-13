
package com.library.fines_service.entity;

import com.library.fines_service.exception.BusinessRuleException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fines", uniqueConstraints = @UniqueConstraint(name = "uk_fine_loan", columnNames = "loan_id"))
public class Fine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "loan_id", nullable = false, unique = true)
    private Long loanId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(name = "book_id")
    private Long bookId;

    @Column(name = "book_copy_id", nullable = false)
    private Long bookCopyId;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "return_date", nullable = false)
    private LocalDate returnDate;

    @Column(name = "overdue_days", nullable = false)
    private int overdueDays;

    @Column(name = "daily_rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyRate;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FineStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected Fine() { }

    public Fine(Long loanId, Long memberId, Long bookId, Long bookCopyId,
                LocalDate dueDate, LocalDate returnDate, int overdueDays, BigDecimal dailyRate) {
        this.loanId = loanId;
        this.memberId = memberId;
        this.bookId = bookId;
        this.bookCopyId = bookCopyId;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.overdueDays = overdueDays;
        this.dailyRate = dailyRate;
        this.totalAmount = dailyRate.multiply(BigDecimal.valueOf(overdueDays));  // FR-FIN-02
        this.status = FineStatus.UNPAID;
        this.createdAt = LocalDateTime.now();
    }

    /** BR-12: a fine that is already PAID cannot be paid again. */
    public void assertUnpaid() {
        if (status == FineStatus.PAID) {
            throw new BusinessRuleException("Fine " + id + " is already paid");
        }
    }

    /** BR-11 / FR-FIN-07: called only after a Librarian recorded the cash payment. */
    public void markPaid() {
        assertUnpaid();
        status = FineStatus.PAID;
    }

    public Long getId() { return id; }
    public Long getLoanId() { return loanId; }
    public Long getMemberId() { return memberId; }
    public Long getBookId() { return bookId; }
    public Long getBookCopyId() { return bookCopyId; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public int getOverdueDays() { return overdueDays; }
    public BigDecimal getDailyRate() { return dailyRate; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public FineStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
