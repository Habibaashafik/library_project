package com.library.book_service.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.library.book_service.domain.enums.CopyStatus;
import com.library.book_service.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

class BookCopyTest {
    private BookCopy copy() {
        return new BookCopy(new Book("t", "a", "i", "Programming"), "B-1", "A1");
    }

    @Test
    void newCopyIsAvailable() {
        assertThat(copy().isAvailable()).isTrue();
    }

    @Test
    void markAsBorrowedWorksOnlyOnAnAvailableCopy() {
        BookCopy c = copy();
        c.markAsBorrowed();
        assertThat(c.getCopyStatus()).isEqualTo(CopyStatus.BORROWED);
        assertThatThrownBy(c::markAsBorrowed)
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void markAsAvailableMakesTheCopyAvailableAgain() {
        BookCopy c = copy();
        c.markAsBorrowed();
        c.markAsAvailable();
        assertThat(c.isAvailable()).isTrue();
    }
}
