package com.library.loan_service.repository;

import com.library.loan_service.domain.RenewalRequest;
import com.library.loan_service.domain.RenewalStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RenewalRequestRepository extends JpaRepository<RenewalRequest, Long> {
    List<RenewalRequest> findByStatusOrderByRequestDateAsc(RenewalStatus status);
    List<RenewalRequest> findByMemberIdOrderByRequestDateDesc(Long memberId);
    List<RenewalRequest> findByLoanIdAndStatus(Long loanId, RenewalStatus status);
}
