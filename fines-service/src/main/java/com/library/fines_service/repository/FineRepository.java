package com.library.fines_service.repository;

import com.library.fines_service.entity.Fine;
import com.library.fines_service.entity.FineStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FineRepository extends JpaRepository<Fine, Long> {
    Optional<Fine> findByLoanId(Long loanId);
    List<Fine> findAllByMemberIdOrderByCreatedAtDesc(Long memberId);
    List<Fine> findAllByStatusOrderByCreatedAtDesc(FineStatus status);
}
