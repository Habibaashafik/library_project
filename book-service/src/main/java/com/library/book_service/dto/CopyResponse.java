package com.library.book_service.dto;

import com.library.book_service.domain.BookCopy;
import com.library.book_service.domain.enums.CopyStatus;

public record CopyResponse(Long id, Long bookId, CopyStatus status, String barcode, String shelfLocation) {
    public static CopyResponse from(BookCopy c) {
        return new CopyResponse(c.getId(), c.getBook().getId(), c.getCopyStatus(),
                c.getBarcode(), c.getShelfLocation());
    }
}
