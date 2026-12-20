package com.example.violationmanagementsystem.repo;

import com.example.violationmanagementsystem.entity.VimViolation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VimViolationRepo extends JpaRepository<VimViolation, Long> {

    boolean existsByEventId(String eventId);
}
