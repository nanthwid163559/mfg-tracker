package com.example.mfgtracker.repository;

import com.example.mfgtracker.domain.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResourceRepository extends JpaRepository<Resource, Long> {
    List<Resource> findAllByOrderByTypeAscCodeAsc();
}
