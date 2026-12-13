package com.library.loan_service.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.library.loan_service.client.BookServiceAdapter;
import com.library.loan_service.domain.Loan;
import com.library.loan_service.domain.LoanStatus;
import com.library.loan_service.event.LateReturnConfirmedEvent;
import com.library.loan_service.repository.LoanRepository;
import com.library.loan_service.repository.RenewalRequestRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock LoanRepository loans;
    @Mock RenewalRequestRepository renewals;
    @Mock BookServiceAdapter books;
    @Mock ApplicationEventPublisher events;

    LoanService service;

    @BeforeEach
    void setUp() {
        service = new LoanService(loans, renewals, books, events);
    }

    @Test
    void lateReturnPublishesFineEvent() {
        Loan loan = new Loan(1L, 5L, 2L, 10L, LocalDate.now().minusDays(20), LocalDate.now().minusDays(5));
        when(loans.findById(3L)).thenReturn(Optional.of(loan));
        when(loans.save(any(Loan.class))).thenAnswer(i -> i.getArgument(0));

        service.confirmReturn(99L, 3L);

        assertEquals(LoanStatus.RETURNED, loan.getStatus());
        verify(books).releaseCopy(5L);
        verify(events).publishEvent(any(LateReturnConfirmedEvent.class));
    }

    @Test
    void onTimeReturnDoesNotPublishFineEvent() {
        Loan loan = new Loan(1L, 5L, 2L, 10L, LocalDate.now().minusDays(3), LocalDate.now().plusDays(5));
        when(loans.findById(3L)).thenReturn(Optional.of(loan));
        when(loans.save(any(Loan.class))).thenAnswer(i -> i.getArgument(0));

        service.confirmReturn(99L, 3L);

        assertEquals(LoanStatus.RETURNED, loan.getStatus());
        verify(events, never()).publishEvent(any(Object.class));
    }
}
