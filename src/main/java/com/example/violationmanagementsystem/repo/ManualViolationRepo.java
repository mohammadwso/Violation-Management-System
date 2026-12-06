package com.example.violationmanagementsystem.repo;

import com.example.violationmanagementsystem.entity.ManualViolation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ManualViolationRepo extends JpaRepository<ManualViolation, Long> {
    Page<ManualViolation> findByInspectorId(Long inspectorId, Pageable pageable);

    Optional<ManualViolation> findByIdAndInspectorId(Long id, Long inspectorId);
}
