package com.example.mfgtracker.repository;

import com.example.mfgtracker.domain.ProcessStep;
import com.example.mfgtracker.domain.StepResourceRequirement;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StepResourceRequirementRepository extends JpaRepository<StepResourceRequirement, Long> {
    @EntityGraph(attributePaths = "resource")
    List<StepResourceRequirement> findByStep(ProcessStep step);
}
