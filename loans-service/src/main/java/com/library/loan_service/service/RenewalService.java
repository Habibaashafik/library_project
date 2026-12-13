package com.library.loan_service.service;

import com.library.loan_service.config.LoanProperties;
import com.library.loan_service.domain.Loan;
import com.library.loan_service.domain.RenewalRequest;
import com.library.loan_service.domain.RenewalStatus;
import com.library.loan_service.dto.RenewalRequestResponse;
import com.library.loan_service.exception.ForbiddenException;
import com.library.loan_service.exception.NotFoundException;
import com.library.loan_service.repository.LoanRepository;
import com.library.loan_service.repository.RenewalRequestRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RenewalService {

    private static final Logger log = LoggerFactory.getLogger(RenewalService.class);

    private final RenewalRequestRepository renewals;
    private final LoanRepository loans;
    private final LoanProperties props;

    public RenewalService(RenewalRequestRepository renewals, LoanRepository loans, LoanProperties props) {
        this.renewals = renewals;
        this.loans = loans;
        this.props = props;
    }

   
    @Transactional
    public RenewalRequestResponse submit(Long memberId, Long loanId) {
        Loan loan = findLoan(loanId);
        if (!loan.getMemberId().equals(memberId)) {
            throw new ForbiddenException("You can only request renewal of your own loans");
        }
        loan.assertActive();
        return RenewalRequestResponse.from(renewals.save(new RenewalRequest(loanId, memberId)));
    }

    
    @Transactional
    public RenewalRequestResponse approve(Long librarianId, Long renewalId) {
        RenewalRequest request = find(renewalId);
        request.assertPending();
        Loan loan = findLoan(request.getLoanId());
        loan.renew(props.renewalDurationDays());   
        request.approve(librarianId);
        loans.save(loan);
        log.info("Librarian {} approved renewal {}; loan {} new due date {}",
                librarianId, renewalId, loan.getId(), loan.getDueDate());
        return RenewalRequestResponse.from(renewals.save(request));
    }

    @Transactional
    public RenewalRequestResponse reject(Long librarianId, Long renewalId) {
        RenewalRequest request = find(renewalId);
        request.reject(librarianId);              
        return RenewalRequestResponse.from(renewals.save(request));
    }

    @Transactional(readOnly = true)
    public List<RenewalRequestResponse> pending() {
        return renewals.findByStatusOrderByRequestDateAsc(RenewalStatus.PENDING)
                .stream().map(RenewalRequestResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<RenewalRequestResponse> mine(Long memberId) {
        return renewals.findByMemberIdOrderByRequestDateDesc(memberId)
                .stream().map(RenewalRequestResponse::from).toList();
    }

    private RenewalRequest find(Long id) {
        return renewals.findById(id).orElseThrow(() -> new NotFoundException("Renewal request " + id + " not found"));
    }

    private Loan findLoan(Long id) {
        return loans.findById(id).orElseThrow(() -> new NotFoundException("Loan " + id + " not found"));
    }
}
