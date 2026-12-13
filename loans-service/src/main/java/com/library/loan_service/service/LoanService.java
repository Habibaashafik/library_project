package com.library.loan_service.service;

import com.library.loan_service.client.BookServiceAdapter;
import com.library.loan_service.domain.Loan;
import com.library.loan_service.domain.LoanStatus;
import com.library.loan_service.domain.RenewalRequest;
import com.library.loan_service.domain.RenewalStatus;
import com.library.loan_service.dto.LoanResponse;
import com.library.loan_service.event.LateReturnConfirmedEvent;
import com.library.loan_service.exception.ForbiddenException;
import com.library.loan_service.exception.NotFoundException;
import com.library.loan_service.repository.LoanRepository;
import com.library.loan_service.repository.RenewalRequestRepository;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {

    private static final Logger log = LoggerFactory.getLogger(LoanService.class);

    private final LoanRepository loans;
    private final RenewalRequestRepository renewals;
    private final BookServiceAdapter books;
    private final ApplicationEventPublisher events;

    public LoanService(LoanRepository loans, RenewalRequestRepository renewals, BookServiceAdapter books,
                       ApplicationEventPublisher events) {
        this.loans = loans;
        this.renewals = renewals;
        this.books = books;
        this.events = events;
    }

   
    @Transactional(readOnly = true)
    public List<LoanResponse> myLoans(Long memberId, LoanStatus status) {
        List<Loan> result = status == null
                ? loans.findByMemberIdOrderByBorrowDateDesc(memberId)
                : loans.findByMemberIdAndStatusOrderByBorrowDateDesc(memberId, status);
        return result.stream().map(LoanResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> activeLoans() {
        return loans.findByStatusOrderByDueDateAsc(LoanStatus.ACTIVE).stream().map(LoanResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> returnRequests() {
        return loans.findByStatusOrderByDueDateAsc(LoanStatus.RETURN_REQUESTED)
                .stream().map(LoanResponse::from).toList();
    }

    
    @Transactional
    public LoanResponse requestReturn(Long memberId, Long loanId) {
        Loan loan = find(loanId);
        if (!loan.getMemberId().equals(memberId)) {
            throw new ForbiddenException("You can only request return of your own loans");
        }
        loan.requestReturn();
        return LoanResponse.from(loans.save(loan));
    }

   
    @Transactional
    public LoanResponse confirmReturn(Long librarianId, Long loanId) {
        Loan loan = find(loanId);
        loan.assertReturnable();
        books.releaseCopy(loan.getBookCopyId());
        loan.confirmReturn(librarianId, LocalDate.now());
        Loan saved = loans.save(loan);

        
        List<RenewalRequest> pending = renewals.findByLoanIdAndStatus(loanId, RenewalStatus.PENDING);
        pending.forEach(r -> r.reject(librarianId));
        renewals.saveAll(pending);

       
        if (saved.overdueDays(LocalDate.now()) > 0) {
            events.publishEvent(new LateReturnConfirmedEvent(saved.getId()));
        }

        log.info("Librarian {} confirmed return of loan {} (overdue days: {})",
                librarianId, loanId, saved.overdueDays(LocalDate.now()));
        return LoanResponse.from(saved);
    }

   
    @Transactional(readOnly = true)
    public LoanResponse get(Long loanId) {
        return LoanResponse.from(find(loanId));
    }

   
    @Transactional(readOnly = true)
    public List<LoanResponse> overdue() {
        return loans.findByStatusInAndDueDateBeforeOrderByDueDateAsc(
                        List.of(LoanStatus.ACTIVE, LoanStatus.RETURN_REQUESTED), LocalDate.now())
                .stream().map(LoanResponse::from).toList();
    }

    private Loan find(Long id) {
        return loans.findById(id).orElseThrow(() -> new NotFoundException("Loan " + id + " not found"));
    }
}
