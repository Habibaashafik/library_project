package com.library.loan_service.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.library.loan_service.config.LoanProperties;
import com.library.loan_service.domain.Loan;
import com.library.loan_service.domain.RenewalRequest;
import com.library.loan_service.domain.RenewalStatus;
import com.library.loan_service.exception.BusinessRuleException;
import com.library.loan_service.repository.LoanRepository;
import com.library.loan_service.repository.RenewalRequestRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RenewalServiceTest {

    @Mock RenewalRequestRepository renewals;
    @Mock LoanRepository loans;

    RenewalService service;
    Loan loan;

    @BeforeEach
    void setUp() {
        service = new RenewalService(renewals, loans, new LoanProperties(14, 7));
        loan = new Loan(1L, 5L, 2L, 10L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 15));
    }

    @Test
    void submitDoesNotChangeDueDate() {
        when(loans.findById(3L)).thenReturn(Optional.of(loan));
        when(renewals.save(any(RenewalRequest.class))).thenAnswer(i -> i.getArgument(0));

        service.submit(1L, 3L);

        assertEquals(LocalDate.of(2026, 1, 15), loan.getDueDate());
    }

    @Test
    void approvalExtendsDueDate() {
        RenewalRequest request = new RenewalRequest(3L, 1L);
        when(renewals.findById(7L)).thenReturn(Optional.of(request));
        when(loans.findById(3L)).thenReturn(Optional.of(loan));
        when(renewals.save(any(RenewalRequest.class))).thenAnswer(i -> i.getArgument(0));

        service.approve(99L, 7L);

        assertEquals(LocalDate.of(2026, 1, 22), loan.getDueDate());
        assertEquals(RenewalStatus.APPROVED, request.getStatus());
    }

    @Test
    void rejectionKeepsOriginalDueDate() {
        RenewalRequest request = new RenewalRequest(3L, 1L);
        when(renewals.findById(7L)).thenReturn(Optional.of(request));
        when(renewals.save(any(RenewalRequest.class))).thenAnswer(i -> i.getArgument(0));

        service.reject(99L, 7L);

        assertEquals(LocalDate.of(2026, 1, 15), loan.getDueDate());
        assertEquals(RenewalStatus.REJECTED, request.getStatus());
    }

    @Test
    void cannotRenewLoanThatIsNoLongerActive() {
        loan.requestReturn();
        when(loans.findById(3L)).thenReturn(Optional.of(loan));
        assertThrows(BusinessRuleException.class, () -> service.submit(1L, 3L));
    }
}
