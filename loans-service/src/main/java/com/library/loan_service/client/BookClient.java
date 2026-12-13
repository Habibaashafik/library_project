package com.library.loan_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;


@FeignClient(name = "book-service")
public interface BookClient {

    @GetMapping("/api/books/copies/{copyId}")
    BookCopyResponse getCopy(@PathVariable("copyId") Long copyId);

    @PostMapping("/api/books/copies/{copyId}/borrow")
    BookCopyResponse markBorrowed(@PathVariable("copyId") Long copyId);

    @PostMapping("/api/books/copies/{copyId}/return")
    BookCopyResponse markAvailable(@PathVariable("copyId") Long copyId);
}
