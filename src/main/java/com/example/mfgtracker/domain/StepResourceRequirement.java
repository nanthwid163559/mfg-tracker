package com.example.mfgtracker.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"step_id", "resource_id"}))
public class StepResourceRequirement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private ProcessStep step;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Resource resource;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal quantityPerUnit;

    protected StepResourceRequirement() { }

    public StepResourceRequirement(ProcessStep step, Resource resource, BigDecimal quantityPerUnit) {
        this.step = step;
        this.resource = resource;
        this.quantityPerUnit = quantityPerUnit;
    }

    public Long getId() { return id; }
    public ProcessStep getStep() { return step; }
    public Resource getResource() { return resource; }
    public BigDecimal getQuantityPerUnit() { return quantityPerUnit; }
}
