package com.example.mfgtracker.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class ResourceConsumption {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private ProductionOrder order;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private ProcessStep step;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Resource resource;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal quantity;

    @Column(nullable = false)
    private Instant consumedAt = Instant.now();

    protected ResourceConsumption() { }

    public ResourceConsumption(ProductionOrder order, ProcessStep step, Resource resource, BigDecimal quantity) {
        this.order = order;
        this.step = step;
        this.resource = resource;
        this.quantity = quantity;
    }

    public Long getId() { return id; }
    public ProductionOrder getOrder() { return order; }
    public ProcessStep getStep() { return step; }
    public Resource getResource() { return resource; }
    public BigDecimal getQuantity() { return quantity; }
    public Instant getConsumedAt() { return consumedAt; }
}
