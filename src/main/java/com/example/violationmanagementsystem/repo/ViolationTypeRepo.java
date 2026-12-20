package com.example.violationmanagementsystem.repo;

import com.example.violationmanagementsystem.entity.ViolationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ViolationTypeRepo extends JpaRepository<ViolationType, Integer> {
    Optional<ViolationType> findByCode(String code);
}
