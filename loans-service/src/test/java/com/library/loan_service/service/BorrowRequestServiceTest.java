package com.library.loan_service.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.library.loan_service.client.BookCopyResponse;
import com.library.loan_service.client.BookServiceAdapter;
import com.library.loan_service.config.LoanProperties;
import com.library.loan_service.domain.BorrowRequest;
import com.library.loan_service.domain.BorrowRequestStatus;
import com.library.loan_service.domain.Loan;
import com.library.loan_service.domain.LoanStatus;
import com.library.loan_service.dto.LoanResponse;
import com.library.loan_service.exception.BusinessRuleException;
import com.library.loan_service.exception.ForbiddenException;
import com.library.loan_service.repository.BorrowRequestRepository;
import com.library.loan_service.repository.LoanRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BorrowRequestServiceTest {

    @Mock BorrowRequestRepository requests;
    @Mock LoanRepository loans;
    @Mock BookServiceAdapter books;

    BorrowRequestService service;

    @BeforeEach
    void setUp() {
        service = new BorrowRequestService(requests, loans, books, new LoanProperties(14, 7));
    }

    @Test
    void cannotRequestUnavailableCopy() {
        when(books.getCopy(5L)).thenReturn(new BookCopyResponse(5L, 1L, "BORROWED"));
        assertThrows(BusinessRuleException.class, () -> service.submit(1L, 5L));
        verify(requests, never()).save(any());
    }

    @Test
    void approvalCreatesActiveLoanAndBorrowsCopy() {
        BorrowRequest request = new BorrowRequest(10L, 5L, 1L);
        when(requests.findById(1L)).thenReturn(Optional.of(request));
        when(requests.save(any(BorrowRequest.class))).thenAnswer(i -> i.getArgument(0));
        when(loans.save(any(Loan.class))).thenAnswer(i -> i.getArgument(0));

        LoanResponse loan = service.approve(99L, 1L);

        verify(books).borrowCopy(5L);
        assertEquals(BorrowRequestStatus.APPROVED, request.getStatus());
        assertEquals(LoanStatus.ACTIVE, loan.status());
        assertEquals(LocalDate.now().plusDays(14), loan.dueDate());
    }

    @Test
    void approvalFailsWhenCopyTakenByAnotherRequest() {
        BorrowRequest request = new BorrowRequest(10L, 5L, 1L);
        when(requests.findById(1L)).thenReturn(Optional.of(request));
        doThrow(new BusinessRuleException("taken")).when(books).borrowCopy(5L);

        assertThrows(BusinessRuleException.class, () -> service.approve(99L, 1L));
        assertEquals(BorrowRequestStatus.PENDING, request.getStatus());
        verify(loans, never()).save(any());
    }

    @Test
    void nonPendingRequestCannotBeApproved() {
        BorrowRequest request = new BorrowRequest(10L, 5L, 1L);
        request.cancel();
        when(requests.findById(1L)).thenReturn(Optional.of(request));

        assertThrows(BusinessRuleException.class, () -> service.approve(99L, 1L));
        verify(books, never()).borrowCopy(any());
    }

    @Test
    void memberCannotCancelSomeoneElsesRequest() {
        BorrowRequest request = new BorrowRequest(10L, 5L, 1L);
        when(requests.findById(1L)).thenReturn(Optional.of(request));
        assertThrows(ForbiddenException.class, () -> service.cancel(11L, 1L));
    }
}
