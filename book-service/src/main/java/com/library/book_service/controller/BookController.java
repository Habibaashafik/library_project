package com.library.book_service.controller;

import com.library.book_service.dto.BookRequest;
import com.library.book_service.dto.BookResponse;
import com.library.book_service.security.CurrentUser;
import com.library.book_service.security.Role;
import com.library.book_service.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    @Operation(summary = "List every book with its copy counts (any logged-in user)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "All books, including books with no available copy"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid identity headers")
    })
    public List<BookResponse> getAllBooks(CurrentUser user) {
        return bookService.getAllBooks();
    }

    @GetMapping(params = "keyword")
    @Operation(summary = "Search by one keyword in title, author, ISBN or category (any logged-in user)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching books, including books with no available copy"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid identity headers")
    })
    public List<BookResponse> searchBooks(CurrentUser user, @RequestParam("keyword") String keyword) {
        return bookService.searchBooks(keyword);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one book with copy counts and availability")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book found"),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    public BookResponse getBookById(CurrentUser user, @PathVariable("id") Long id) {
        return bookService.getBookById(id);
    }

    @GetMapping("/{id}/availability")
    @Operation(summary = "true when the book has at least one AVAILABLE copy")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "true / false"),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    public Boolean checkAvailability(CurrentUser user, @PathVariable("id") Long id) {
        return bookService.checkAvailability(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a book (LIBRARIAN)")
    @RequestBody(content = @Content(examples = @ExampleObject(
            name = "valid request",
            value = "{\"title\":\"Clean Code\",\"author\":\"Robert C. Martin\",\"isbn\":\"9780132350884\","
                    + "\"category\":\"Programming\",\"description\":\"A handbook of agile software craftsmanship\"}")))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "403", description = "Role not allowed"),
            @ApiResponse(responseCode = "409", description = "Duplicate ISBN")
    })
    public BookResponse addBook(CurrentUser user,
                                @Valid @org.springframework.web.bind.annotation.RequestBody BookRequest body) {
        user.requireRole(Role.LIBRARIAN);
        return bookService.addBook(body);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a book (LIBRARIAN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "403", description = "Role not allowed"),
            @ApiResponse(responseCode = "404", description = "Book not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate ISBN")
    })
    public BookResponse updateBook(CurrentUser user, @PathVariable("id") Long id,
                                   @Valid @org.springframework.web.bind.annotation.RequestBody BookRequest body) {
        user.requireRole(Role.LIBRARIAN);
        return bookService.updateBook(id, body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a book and its copies (LIBRARIAN)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted"),
            @ApiResponse(responseCode = "403", description = "Role not allowed"),
            @ApiResponse(responseCode = "404", description = "Book not found"),
            @ApiResponse(responseCode = "409", description = "A copy of this book is currently borrowed")
    })
    public void deleteBook(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.LIBRARIAN);
        bookService.deleteBook(id);
    }
}
