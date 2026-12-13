package com.library.loan_service.domain;

import static org.junit.jupiter.api.Assertions.*;

import com.library.loan_service.exception.BusinessRuleException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LoanRulesTest {

    private Loan newLoan() {
        return new Loan(1L, 5L, 2L, 10L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 15));
    }

    @Test
    void renewalMovesDueDateOnlyForActiveLoan() {
        Loan loan = newLoan();
        loan.renew(7);
        assertEquals(LocalDate.of(2026, 1, 22), loan.getDueDate());

        loan.requestReturn();
        assertThrows(BusinessRuleException.class, () -> loan.renew(7));
        assertEquals(LocalDate.of(2026, 1, 22), loan.getDueDate());
    }

    @Test
    void returnedLoanCannotBeReturnedAgain() {
        Loan loan = newLoan();
        loan.confirmReturn(99L, LocalDate.of(2026, 1, 20));
        assertEquals(LoanStatus.RETURNED, loan.getStatus());
        assertEquals(5, loan.overdueDays(LocalDate.of(2026, 3, 1)));
        assertThrows(BusinessRuleException.class, () -> loan.confirmReturn(99L, LocalDate.of(2026, 1, 21)));
    }

    @Test
    void borrowRequestDecidedOnlyWhilePending() {
        BorrowRequest request = new BorrowRequest(1L, 5L, 2L);
        request.cancel();
        assertThrows(BusinessRuleException.class, () -> request.approve(9L));
        assertThrows(BusinessRuleException.class, () -> request.reject(9L));
        assertThrows(BusinessRuleException.class, request::cancel);
    }

    @Test
    void renewalRequestDecidedOnlyWhilePending() {
        RenewalRequest request = new RenewalRequest(1L, 1L);
        request.reject(9L);
        assertThrows(BusinessRuleException.class, () -> request.approve(9L));
    }
}
