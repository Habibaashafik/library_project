package com.library.book_service.domain;

import com.library.book_service.domain.enums.CopyStatus;
import com.library.book_service.exception.BusinessRuleException;
import jakarta.persistence.*;

@Entity
@Table(name = "book_copies")
public class BookCopy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false, unique = true, length = 50)
    private String barcode;

    @Enumerated(EnumType.STRING)
    @Column(name = "copy_status", nullable = false, length = 20)
    private CopyStatus copyStatus = CopyStatus.AVAILABLE;

    @Column(length = 100)
    private String shelfLocation;

    protected BookCopy() {
    }

    public BookCopy(Book book, String barcode, String shelfLocation) {
        this.book = book;
        this.barcode = barcode;
        this.shelfLocation = shelfLocation;
    }

    public Long getId() { return id; }
    public Book getBook() { return book; }
    public String getBarcode() { return barcode; }
    public CopyStatus getCopyStatus() { return copyStatus; }
    public String getShelfLocation() { return shelfLocation; }

    public void setBarcode(String barcode) { this.barcode = barcode; }
    public void setShelfLocation(String shelfLocation) { this.shelfLocation = shelfLocation; }

    public boolean isAvailable() {
        return copyStatus == CopyStatus.AVAILABLE;
    }

    public void markAsBorrowed() {
        if (!isAvailable()) {
            throw new BusinessRuleException("Copy " + id + " is not available (status " + copyStatus + ")");
        }
        this.copyStatus = CopyStatus.BORROWED;
    }

    public void markAsAvailable() {
        this.copyStatus = CopyStatus.AVAILABLE;
    }
}
