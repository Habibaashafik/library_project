package com.library.book_service.dto;

import com.library.book_service.domain.Book;

public record BookResponse(Long id, String title, String author, String isbn,
                           String category, String description,
                           long totalCopies, long availableCopies, boolean available) {
    public static BookResponse from(Book b, long total, long available) {
        return new BookResponse(b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(),
                b.getCategory(), b.getDescription(), total, available, available > 0);
    }
}
