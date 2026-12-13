package com.library.loan_service.repository;

import com.library.loan_service.domain.BorrowRequest;
import com.library.loan_service.domain.BorrowRequestStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BorrowRequestRepository extends JpaRepository<BorrowRequest, Long> {
    List<BorrowRequest> findByStatusOrderByRequestDateAsc(BorrowRequestStatus status);
    List<BorrowRequest> findByMemberIdOrderByRequestDateDesc(Long memberId);
}
