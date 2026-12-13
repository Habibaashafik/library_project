package com.library.fines_service.repository;

import com.library.fines_service.entity.FinePayment;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinePaymentRepository extends JpaRepository<FinePayment, Long> {
    @EntityGraph(attributePaths = "fine")
    List<FinePayment> findAllByOrderByPaymentDateDesc();
}
