package com.library.loan_service.client;

public record BookCopyResponse(Long id, Long bookId, String status) {

    public boolean isAvailable() {
        return "AVAILABLE".equalsIgnoreCase(status);
    }
}
