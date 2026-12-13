package com.library.book_service.service;

import static com.library.book_service.domain.enums.CopyStatus.AVAILABLE;
import static com.library.book_service.domain.enums.CopyStatus.BORROWED;

import com.library.book_service.domain.Book;
import com.library.book_service.domain.BookCopy;
import com.library.book_service.dto.CopyRequest;
import com.library.book_service.dto.CopyResponse;
import com.library.book_service.exception.BusinessRuleException;
import com.library.book_service.exception.NotFoundException;
import com.library.book_service.repository.BookCopyRepository;
import com.library.book_service.repository.BookRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookCopyService {
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;

    public BookCopyService(BookRepository bookRepository, BookCopyRepository bookCopyRepository) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
    }

    public List<CopyResponse> getCopiesOfBook(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new NotFoundException("Book " + bookId + " not found");
        }
        return bookCopyRepository.findByBookId(bookId).stream()
                .sorted(Comparator.comparing(BookCopy::getId))
                .map(CopyResponse::from).toList();
    }

    public CopyResponse getCopyById(Long copyId) {
        return CopyResponse.from(findCopy(copyId));
    }

    @Transactional
    public CopyResponse addBookCopy(Long bookId, CopyRequest req) {
        Book book = findBook(bookId);
        String barcode = req.barcode().trim();
        if (bookCopyRepository.findByBarcode(barcode).isPresent()) {
            throw new BusinessRuleException("A copy with barcode " + barcode + " already exists");
        }
        return CopyResponse.from(bookCopyRepository.save(new BookCopy(book, barcode, blankToNull(req.shelfLocation()))));
    }

    @Transactional
    public CopyResponse updateBookCopy(Long copyId, CopyRequest req) {
        BookCopy copy = findCopy(copyId);
        String barcode = req.barcode().trim();
        if (bookCopyRepository.findByBarcode(barcode).filter(other -> !other.getId().equals(copyId)).isPresent()) {
            throw new BusinessRuleException("A copy with barcode " + barcode + " already exists");
        }
        copy.setBarcode(barcode);
        copy.setShelfLocation(blankToNull(req.shelfLocation()));
        return CopyResponse.from(copy);
    }

    @Transactional
    public void deleteBookCopy(Long copyId) {
        BookCopy copy = findCopy(copyId);
        if (!copy.isAvailable()) {
            throw new BusinessRuleException("Copy " + copyId + " is borrowed and cannot be removed");
        }
        bookCopyRepository.delete(copy);
    }

    @Transactional
    public CopyResponse borrowCopy(Long copyId) {
        if (bookCopyRepository.changeStatus(copyId, AVAILABLE, BORROWED) == 0) {
            BookCopy copy = findCopy(copyId);
            throw new BusinessRuleException("Copy " + copy.getId()
                    + " is not available (status " + copy.getCopyStatus() + ")");
        }
        return CopyResponse.from(findCopy(copyId));
    }

    @Transactional
    public CopyResponse returnCopy(Long copyId) {
        bookCopyRepository.changeStatus(copyId, BORROWED, AVAILABLE);
        return CopyResponse.from(findCopy(copyId));
    }

    private Book findBook(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> new NotFoundException("Book " + id + " not found"));
    }

    private BookCopy findCopy(Long id) {
        return bookCopyRepository.findById(id).orElseThrow(() -> new NotFoundException("Book copy " + id + " not found"));
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
