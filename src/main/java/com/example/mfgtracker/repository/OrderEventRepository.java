package com.example.mfgtracker.repository;

import com.example.mfgtracker.domain.OrderEvent;
import com.example.mfgtracker.domain.ProductionOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderEventRepository extends JpaRepository<OrderEvent, Long> {
    List<OrderEvent> findByOrderOrderByIdAsc(ProductionOrder order);
}
