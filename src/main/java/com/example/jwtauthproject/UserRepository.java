package com.example.jwtauthproject;

import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository // ← Tell Spring: "This handles database operations"
public interface UserRepository extends JpaRepository<User, Long> {
    // We inherit these from JpaRepository:
    // - save(User user)          - Save/update user
    // - findById(Long id)        - Find user by ID
    // - delete(User user)        - Delete user
    // - findAll()                - Get all users
    // - deleteById(Long id)      - Delete by ID

    // We add our custom methods:
    Optional<User> findByUsername(String username);
    // ↑ Find user by username
    // Optional = User might not exist (return empty if not found)

    Boolean existsByUsername(String username);
    // ↑ Check if username already exists
    // Returns true or false

    Boolean existsByEmail(String email);
    // ↑ Check if email already exists
}