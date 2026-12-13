package com.library.book_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 150) String author,
        @NotBlank @Size(max = 20) String isbn,
        @NotBlank @Size(max = 100) String category,
        @Size(max = 1000) String description) { }
