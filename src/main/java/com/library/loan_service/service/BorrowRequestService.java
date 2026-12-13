package com.library.loan_service.service;

import com.library.loan_service.client.BookCopyResponse;
import com.library.loan_service.client.BookServiceAdapter;
import com.library.loan_service.config.LoanProperties;
import com.library.loan_service.domain.BorrowRequest;
import com.library.loan_service.domain.BorrowRequestStatus;
import com.library.loan_service.domain.Loan;
import com.library.loan_service.dto.BorrowRequestResponse;
import com.library.loan_service.dto.LoanResponse;
import com.library.loan_service.exception.BusinessRuleException;
import com.library.loan_service.exception.ForbiddenException;
import com.library.loan_service.exception.NotFoundException;
import com.library.loan_service.repository.BorrowRequestRepository;
import com.library.loan_service.repository.LoanRepository;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BorrowRequestService {

    private static final Logger log = LoggerFactory.getLogger(BorrowRequestService.class);

    private final BorrowRequestRepository requests;
    private final LoanRepository loans;
    private final BookServiceAdapter books;
    private final LoanProperties props;

    public BorrowRequestService(BorrowRequestRepository requests, LoanRepository loans,
                                BookServiceAdapter books, LoanProperties props) {
        this.requests = requests;
        this.loans = loans;
        this.books = books;
        this.props = props;
    }

    @Transactional
    public BorrowRequestResponse submit(Long memberId, Long bookCopyId) {
        BookCopyResponse copy = books.getCopy(bookCopyId);
        if (!copy.isAvailable()) {
            throw new BusinessRuleException("Book copy " + bookCopyId + " is not available");
        }
        BorrowRequest saved = requests.save(new BorrowRequest(memberId, bookCopyId, copy.bookId()));
        log.info("Member {} submitted borrow request {} for copy {}", memberId, saved.getId(), bookCopyId);
        return BorrowRequestResponse.from(saved);
    }

    @Transactional
    public BorrowRequestResponse cancel(Long memberId, Long requestId) {
        BorrowRequest request = find(requestId);
        if (!request.getMemberId().equals(memberId)) {
            throw new ForbiddenException("You can only cancel your own borrow requests");
        }
        request.cancel();
        return BorrowRequestResponse.from(requests.save(request));
    }

    @Transactional
    public LoanResponse approve(Long librarianId, Long requestId) {
        BorrowRequest request = find(requestId);
        request.assertPending();

        
        books.borrowCopy(request.getBookCopyId());
        try {
            request.approve(librarianId);
            requests.save(request);
            LocalDate today = LocalDate.now();
            Loan loan = loans.save(new Loan(request.getMemberId(), request.getBookCopyId(), request.getBookId(),
                    request.getId(), today, today.plusDays(props.defaultDurationDays())));
            log.info("Librarian {} approved request {} -> loan {}", librarianId, requestId, loan.getId());
            return LoanResponse.from(loan);
        } catch (RuntimeException e) {
            compensate(request.getBookCopyId());
            throw e;
        }
    }

    
    @Transactional
    public BorrowRequestResponse reject(Long librarianId, Long requestId) {
        BorrowRequest request = find(requestId);
        request.reject(librarianId);
        return BorrowRequestResponse.from(requests.save(request));
    }

  
    @Transactional(readOnly = true)
    public List<BorrowRequestResponse> pending() {
        return requests.findByStatusOrderByRequestDateAsc(BorrowRequestStatus.PENDING)
                .stream().map(BorrowRequestResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BorrowRequestResponse> mine(Long memberId) {
        return requests.findByMemberIdOrderByRequestDateDesc(memberId)
                .stream().map(BorrowRequestResponse::from).toList();
    }

    private BorrowRequest find(Long id) {
        return requests.findById(id)
                .orElseThrow(() -> new NotFoundException("Borrow request " + id + " not found"));
    }

    private void compensate(Long copyId) {
        try {
            books.releaseCopy(copyId);
        } catch (RuntimeException ex) {
            log.error("Could not release copy {} after failed approval - fix manually", copyId, ex);
        }
    }
}
