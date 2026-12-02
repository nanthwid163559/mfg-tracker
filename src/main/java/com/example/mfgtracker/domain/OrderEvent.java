package com.example.mfgtracker.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class OrderEvent {
    public enum Type { CREATED, STEP_ENTERED, COMPLETED, BLOCKED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private ProductionOrder order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type;

    private String fromStep;
    private String toStep;

    @Column(length = 500)
    private String message;

    @Column(nullable = false)
    private Instant occurredAt = Instant.now();

    protected OrderEvent() { }

    public OrderEvent(ProductionOrder order, Type type, String fromStep, String toStep, String message) {
        this.order = order;
        this.type = type;
        this.fromStep = fromStep;
        this.toStep = toStep;
        this.message = message;
    }

    public Long getId() { return id; }
    public ProductionOrder getOrder() { return order; }
    public Type getType() { return type; }
    public String getFromStep() { return fromStep; }
    public String getToStep() { return toStep; }
    public String getMessage() { return message; }
    public Instant getOccurredAt() { return occurredAt; }
}
