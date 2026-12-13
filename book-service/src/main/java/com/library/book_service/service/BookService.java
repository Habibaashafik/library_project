package com.library.book_service.service;

import static com.library.book_service.domain.enums.CopyStatus.AVAILABLE;
import static com.library.book_service.domain.enums.CopyStatus.BORROWED;

import com.library.book_service.domain.Book;
import com.library.book_service.dto.BookRequest;
import com.library.book_service.dto.BookResponse;
import com.library.book_service.exception.BusinessRuleException;
import com.library.book_service.exception.NotFoundException;
import com.library.book_service.repository.BookCopyRepository;
import com.library.book_service.repository.BookRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookService {
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;

    public BookService(BookRepository bookRepository, BookCopyRepository bookCopyRepository) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
    }

    public List<BookResponse> getAllBooks() {
        return searchBooks(null);
    }

    public BookResponse getBookById(Long id) {
        return toResponse(findBook(id));
    }

    public List<BookResponse> searchBooks(String keyword) {
        return bookRepository.search(blankIfNull(keyword)).stream().map(this::toResponse).toList();
    }

    @Transactional
    public BookResponse addBook(BookRequest req) {
        String isbn = req.isbn().trim();
        if (bookRepository.findByIsbn(isbn).isPresent()) {
            throw new BusinessRuleException("A book with ISBN " + isbn + " already exists");
        }
        Book book = new Book(req.title().trim(), req.author().trim(), isbn, req.category().trim());
        book.setDescription(blankToNull(req.description()));
        return toResponse(bookRepository.save(book));
    }

    @Transactional
    public BookResponse updateBook(Long id, BookRequest req) {
        Book book = findBook(id);
        String isbn = req.isbn().trim();
        if (bookRepository.findByIsbn(isbn).filter(other -> !other.getId().equals(id)).isPresent()) {
            throw new BusinessRuleException("A book with ISBN " + isbn + " already exists");
        }
        book.updateDetails(req.title().trim(), req.author().trim(), isbn,
                req.category().trim(), blankToNull(req.description()));
        return toResponse(book);
    }

    @Transactional
    public void deleteBook(Long id) {
        Book book = findBook(id);
        if (bookCopyRepository.existsByBookIdAndCopyStatus(id, BORROWED)) {
            throw new BusinessRuleException("Book " + id + " has borrowed copies and cannot be deleted");
        }
        bookCopyRepository.deleteByBookId(id);
        bookRepository.delete(book);
    }

    public Boolean checkAvailability(Long bookId) {
        return findBook(bookId).isAvailable();
    }

    private Book findBook(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> new NotFoundException("Book " + id + " not found"));
    }

    private static String blankIfNull(String s) {
        return s == null ? "" : s.trim();
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private BookResponse toResponse(Book b) {
        return BookResponse.from(b, bookCopyRepository.countByBookId(b.getId()),
                bookCopyRepository.countByBookIdAndCopyStatus(b.getId(), AVAILABLE));
    }
}
