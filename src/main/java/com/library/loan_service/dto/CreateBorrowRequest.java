package com.library.loan_service.dto;

import jakarta.validation.constraints.NotNull;

public record CreateBorrowRequest(@NotNull(message = "bookCopyId is required") Long bookCopyId) {
}
