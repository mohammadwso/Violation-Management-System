package com.example.violationmanagementsystem.repo;

import com.example.violationmanagementsystem.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {

    // Load the role in the same query (join) instead of a second select
    @EntityGraph(attributePaths = "role")
    Optional<User> findUserByUsername(String username);

    @Override
    @EntityGraph(attributePaths = "role")
    Optional<User> findById(Long id);

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByNationalId(String nationalId);
}
