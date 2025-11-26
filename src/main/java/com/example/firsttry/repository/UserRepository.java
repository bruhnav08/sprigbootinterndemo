package com.example.firsttry.repository;

import com.example.firsttry.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Finds a user by their unique username (used for login)
    Optional<User> findByUsername(String username);

    // Checks if a username already exists (used during registration)
    boolean existsByUsername(String username);

    // Checks if an email already exists (used during registration)
    boolean existsByEmail(String email);
}