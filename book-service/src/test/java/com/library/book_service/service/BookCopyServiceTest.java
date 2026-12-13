package com.library.book_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.library.book_service.domain.Book;
import com.library.book_service.domain.BookCopy;
import com.library.book_service.domain.enums.CopyStatus;
import com.library.book_service.dto.CopyRequest;
import com.library.book_service.exception.BusinessRuleException;
import com.library.book_service.exception.NotFoundException;
import com.library.book_service.repository.BookCopyRepository;
import com.library.book_service.repository.BookRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookCopyServiceTest {
    @Mock BookRepository bookRepository;
    @Mock BookCopyRepository bookCopyRepository;
    @InjectMocks BookCopyService service;

    private Book book() {
        return new Book("t", "a", "i", "Programming");
    }

    private BookCopy copy() {
        return new BookCopy(book(), "B-1", "A1");
    }

    @Test
    void borrowSucceedsWhenAtomicUpdateChangesOneRow() {
        when(bookCopyRepository.changeStatus(1L, CopyStatus.AVAILABLE, CopyStatus.BORROWED)).thenReturn(1);
        when(bookCopyRepository.findById(1L)).thenReturn(Optional.of(copy()));
        assertThat(service.borrowCopy(1L)).isNotNull();
    }

    @Test
    void borrowFailsWith409WhenNotAvailable() {
        when(bookCopyRepository.changeStatus(1L, CopyStatus.AVAILABLE, CopyStatus.BORROWED)).thenReturn(0);
        when(bookCopyRepository.findById(1L)).thenReturn(Optional.of(copy()));
        assertThatThrownBy(() -> service.borrowCopy(1L)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void borrowFailsWith404WhenCopyMissing() {
        when(bookCopyRepository.changeStatus(9L, CopyStatus.AVAILABLE, CopyStatus.BORROWED)).thenReturn(0);
        when(bookCopyRepository.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.borrowCopy(9L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void returnIsIdempotentWhenCopyIsAlreadyAvailable() {
        when(bookCopyRepository.changeStatus(1L, CopyStatus.BORROWED, CopyStatus.AVAILABLE)).thenReturn(0);
        when(bookCopyRepository.findById(1L)).thenReturn(Optional.of(copy()));
        assertThat(service.returnCopy(1L).status()).isEqualTo(CopyStatus.AVAILABLE);
    }

    @Test
    void removeBorrowedCopyIsRejected() {
        BookCopy c = copy();
        c.markAsBorrowed();
        when(bookCopyRepository.findById(2L)).thenReturn(Optional.of(c));
        assertThatThrownBy(() -> service.deleteBookCopy(2L)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void addCopyCreatesAnAvailableCopy() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book()));
        when(bookCopyRepository.findByBarcode("B-1")).thenReturn(Optional.empty());
        when(bookCopyRepository.save(any(BookCopy.class))).thenAnswer(i -> i.getArgument(0));
        assertThat(service.addBookCopy(1L, new CopyRequest(" B-1 ", "A1")).status()).isEqualTo(CopyStatus.AVAILABLE);
    }

    @Test
    void addCopyWithDuplicateBarcodeIsRejected() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book()));
        when(bookCopyRepository.findByBarcode("B-1")).thenReturn(Optional.of(copy()));
        assertThatThrownBy(() -> service.addBookCopy(1L, new CopyRequest("B-1", "A1")))
                .isInstanceOf(BusinessRuleException.class);
    }
}
