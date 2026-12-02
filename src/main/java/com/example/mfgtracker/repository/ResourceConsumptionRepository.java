package com.example.mfgtracker.repository;

import com.example.mfgtracker.domain.ProductionOrder;
import com.example.mfgtracker.domain.ResourceConsumption;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResourceConsumptionRepository extends JpaRepository<ResourceConsumption, Long> {
    @EntityGraph(attributePaths = {"step", "resource"})
    List<ResourceConsumption> findByOrderOrderByIdAsc(ProductionOrder order);

    @EntityGraph(attributePaths = {"order", "step", "resource"})
    List<ResourceConsumption> findTop20ByOrderByConsumedAtDesc();
}
