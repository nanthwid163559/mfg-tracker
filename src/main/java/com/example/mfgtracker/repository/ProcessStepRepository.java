package com.example.mfgtracker.repository;

import com.example.mfgtracker.domain.ProcessStep;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProcessStepRepository extends JpaRepository<ProcessStep, Long> {
    List<ProcessStep> findAllByOrderBySequenceAsc();

    Optional<ProcessStep> findFirstByOrderBySequenceAsc();

    Optional<ProcessStep> findFirstBySequenceGreaterThanOrderBySequenceAsc(int sequence);
}
