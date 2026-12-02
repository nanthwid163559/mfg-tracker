package com.example.mfgtracker.domain;

import jakarta.persistence.*;

@Entity
public class ProcessStep {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "seq_no", nullable = false, unique = true)
    private int sequence;

    private Integer capacity;

    protected ProcessStep() { }

    public ProcessStep(String code, String name, int sequence, Integer capacity) {
        this.code = code;
        this.name = name;
        this.sequence = sequence;
        this.capacity = capacity;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public int getSequence() { return sequence; }
    public Integer getCapacity() { return capacity; }
}
