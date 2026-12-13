package com.library.book_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CopyRequest(
        @NotBlank @Size(max = 50) String barcode,
        @Size(max = 100) String shelfLocation) { }
