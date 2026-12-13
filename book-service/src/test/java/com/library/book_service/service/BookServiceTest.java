package com.library.book_service.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.library.book_service.domain.Book;
import com.library.book_service.domain.enums.CopyStatus;
import com.library.book_service.dto.BookRequest;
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
class BookServiceTest {
    @Mock BookRepository bookRepository;
    @Mock BookCopyRepository bookCopyRepository;
    @InjectMocks BookService service;

    private Book book() {
        return new Book("t", "a", "i", "Programming");
    }

    @Test
    void addBookWithDuplicateIsbnIsRejected() {
        when(bookRepository.findByIsbn("123")).thenReturn(Optional.of(book()));
        assertThatThrownBy(() -> service.addBook(new BookRequest("t", "a", "123", "Programming", null)))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void deleteBookWithBorrowedCopyIsRejected() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book()));
        when(bookCopyRepository.existsByBookIdAndCopyStatus(1L, CopyStatus.BORROWED)).thenReturn(true);
        assertThatThrownBy(() -> service.deleteBook(1L)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void getMissingBookIs404() {
        when(bookRepository.findById(5L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getBookById(5L)).isInstanceOf(NotFoundException.class);
    }
}
