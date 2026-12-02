package com.example.mfgtracker.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Resource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResourceType type;

    @Column(nullable = false)
    private String unit;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal initialQuantity;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal availableQuantity;

    @Version
    private Long version;

    protected Resource() { }

    public Resource(String code, String name, ResourceType type, String unit, BigDecimal quantity) {
        this.code = code;
        this.name = name;
        this.type = type;
        this.unit = unit;
        this.initialQuantity = quantity;
        this.availableQuantity = quantity;
    }

    public boolean hasEnough(BigDecimal amount) {
        return availableQuantity.compareTo(amount) >= 0;
    }

    public void consume(BigDecimal amount) {
        if (!hasEnough(amount)) {
            throw new IllegalStateException("Not enough " + code);
        }
        this.availableQuantity = availableQuantity.subtract(amount);
    }

    public BigDecimal getUsedQuantity() {
        return initialQuantity.subtract(availableQuantity);
    }

    public int getUsedPercent() {
        if (initialQuantity.signum() == 0) return 0;
        return getUsedQuantity().multiply(BigDecimal.valueOf(100))
                .divide(initialQuantity, 0, java.math.RoundingMode.HALF_UP).intValue();
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public ResourceType getType() { return type; }
    public String getUnit() { return unit; }
    public BigDecimal getInitialQuantity() { return initialQuantity; }
    public BigDecimal getAvailableQuantity() { return availableQuantity; }
}
