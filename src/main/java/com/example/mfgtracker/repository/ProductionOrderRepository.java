package com.example.mfgtracker.repository;

import com.example.mfgtracker.domain.OrderStatus;
import com.example.mfgtracker.domain.ProcessStep;
import com.example.mfgtracker.domain.ProductionOrder;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductionOrderRepository extends JpaRepository<ProductionOrder, Long> {
    @EntityGraph(attributePaths = "currentStep")
    List<ProductionOrder> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "currentStep")
    List<ProductionOrder> findByStatusOrderByCreatedAtAsc(OrderStatus status);

    long countByStatus(OrderStatus status);

    long countByCurrentStep(ProcessStep step);
}
