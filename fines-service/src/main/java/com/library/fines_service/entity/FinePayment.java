package com.library.fines_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FR-FIN-08: payment date, amount and the Librarian who recorded the cash payment. */
@Entity
@Table(name = "fine_payments")
public class FinePayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** unique = one full payment per fine, so a fine can never be paid twice even under concurrent requests. */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fine_id", nullable = false, unique = true,
            foreignKey = @ForeignKey(name = "fk_payment_fine"))
    private Fine fine;

    @Column(name = "amount_paid", nullable = false, precision = 10, scale = 2)
    private BigDecimal amountPaid;

    @Column(name = "payment_date", nullable = false)
    private LocalDateTime paymentDate;

    @Column(name = "recorded_by_librarian_id", nullable = false)
    private Long recordedByLibrarianId;

    @Column(nullable = false, length = 20)
    private String method;

    protected FinePayment() { }

    public FinePayment(Fine fine, BigDecimal amountPaid, Long recordedByLibrarianId) {
        this.fine = fine;
        this.amountPaid = amountPaid;
        this.recordedByLibrarianId = recordedByLibrarianId;
        this.paymentDate = LocalDateTime.now();
        this.method = "CASH";
    }

    public Long getId() { return id; }
    public Fine getFine() { return fine; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public Long getRecordedByLibrarianId() { return recordedByLibrarianId; }
    public String getMethod() { return method; }
}
