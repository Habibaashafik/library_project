package com.library.book_service.controller;
import com.library.book_service.dto.CopyRequest;
import com.library.book_service.dto.CopyResponse;
import com.library.book_service.security.CurrentUser;
import com.library.book_service.security.Role;
import com.library.book_service.service.BookCopyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Book Copies")
public class BookCopyController {
    private final BookCopyService bookCopyService;

    public BookCopyController(BookCopyService bookCopyService) {
        this.bookCopyService = bookCopyService;
    }

    @GetMapping("/{bookId}/copies")
    @Operation(summary = "List the physical copies of a book")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Copies of the book"),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    public List<CopyResponse> getBookCopies(CurrentUser user, @PathVariable("bookId") Long bookId) {
        return bookCopyService.getCopiesOfBook(bookId);
    }

    @PostMapping("/{bookId}/copies")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add one physical copy; barcode is required (LIBRARIAN)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(
            name = "valid request",
            value = "{\"barcode\":\"BC-0001\",\"shelfLocation\":\"Shelf A\"}")))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Copy created as AVAILABLE"),
            @ApiResponse(responseCode = "400", description = "Validation failed (barcode is required)"),
            @ApiResponse(responseCode = "403", description = "Role not allowed"),
            @ApiResponse(responseCode = "404", description = "Book not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate barcode")
    })
    public CopyResponse addBookCopy(CurrentUser user, @PathVariable("bookId") Long bookId,
                                    @Valid @org.springframework.web.bind.annotation.RequestBody CopyRequest body) {
        user.requireRole(Role.LIBRARIAN);
        return bookCopyService.addBookCopy(bookId, body);
    }

    @GetMapping("/copies/{id}")
    @Operation(summary = "Get a copy and its status (used by Loan Service)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Copy found: {id, bookId, status, barcode, shelfLocation}"),
            @ApiResponse(responseCode = "404", description = "Copy not found")
    })
    public CopyResponse getCopyById(CurrentUser user, @PathVariable("id") Long id) {
        return bookCopyService.getCopyById(id);
    }

    @PutMapping("/copies/{id}")
    @Operation(summary = "Update barcode / shelf location of a copy (LIBRARIAN)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(
            name = "valid request",
            value = "{\"barcode\":\"BC-0001\",\"shelfLocation\":\"Shelf B\"}")))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Copy updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "403", description = "Role not allowed"),
            @ApiResponse(responseCode = "404", description = "Copy not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate barcode")
    })
    public CopyResponse updateBookCopy(CurrentUser user, @PathVariable("id") Long id,
                                       @Valid @org.springframework.web.bind.annotation.RequestBody CopyRequest body) {
        user.requireRole(Role.LIBRARIAN);
        return bookCopyService.updateBookCopy(id, body);
    }

    @DeleteMapping("/copies/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove a copy (LIBRARIAN)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Copy removed"),
            @ApiResponse(responseCode = "403", description = "Role not allowed"),
            @ApiResponse(responseCode = "404", description = "Copy not found"),
            @ApiResponse(responseCode = "409", description = "Copy is currently borrowed")
    })
    public void deleteBookCopy(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.LIBRARIAN);
        bookCopyService.deleteBookCopy(id);
    }

    @PostMapping("/copies/{id}/borrow")
    @Operation(summary = "AVAILABLE -> BORROWED, atomic (LIBRARIAN). Called by Loan Service")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Copy is now BORROWED"),
            @ApiResponse(responseCode = "403", description = "Role not allowed"),
            @ApiResponse(responseCode = "404", description = "Copy not found"),
            @ApiResponse(responseCode = "409", description = "Copy is not available")
    })
    public CopyResponse borrowCopy(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.LIBRARIAN);
        return bookCopyService.borrowCopy(id);
    }

    @PostMapping("/copies/{id}/return")
    @Operation(summary = "BORROWED -> AVAILABLE, idempotent (LIBRARIAN). Called by Loan Service")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Copy is now AVAILABLE"),
            @ApiResponse(responseCode = "403", description = "Role not allowed"),
            @ApiResponse(responseCode = "404", description = "Copy not found")
    })
    public CopyResponse returnCopy(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.LIBRARIAN);
        return bookCopyService.returnCopy(id);
    }
}