package com.library.loan_service.repository;

import com.library.loan_service.domain.Loan;
import com.library.loan_service.domain.LoanStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByMemberIdOrderByBorrowDateDesc(Long memberId);
    List<Loan> findByMemberIdAndStatusOrderByBorrowDateDesc(Long memberId, LoanStatus status);
    List<Loan> findByStatusOrderByDueDateAsc(LoanStatus status);
    List<Loan> findByStatusInAndDueDateBeforeOrderByDueDateAsc(Collection<LoanStatus> statuses, LocalDate date);
}
