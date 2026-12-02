package com.example.mfgtracker.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class ProductionOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String orderNo;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    private ProcessStep currentStep;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    private Instant updatedAt = Instant.now();

    private Instant completedAt;

    @Version
    private Long version;

    protected ProductionOrder() { }

    public ProductionOrder(String orderNo, String productName, int quantity) {
        this.orderNo = orderNo;
        this.productName = productName;
        this.quantity = quantity;
    }

    public void moveTo(ProcessStep next) {
        if (isClosed()) {
            throw new IllegalStateException("Order " + orderNo + " is already " + status);
        }
        this.currentStep = next;
        this.status = OrderStatus.IN_PROGRESS;
        this.updatedAt = Instant.now();
    }

    public void complete() {
        if (status != OrderStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only IN_PROGRESS orders can be completed");
        }
        this.currentStep = null;
        this.status = OrderStatus.COMPLETED;
        this.updatedAt = Instant.now();
        this.completedAt = this.updatedAt;
    }

    public boolean isClosed() {
        return status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED;
    }

    public Long getId() { return id; }
    public String getOrderNo() { return orderNo; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public OrderStatus getStatus() { return status; }
    public ProcessStep getCurrentStep() { return currentStep; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getCompletedAt() { return completedAt; }
}
