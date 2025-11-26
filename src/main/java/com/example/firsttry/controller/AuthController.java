package com.example.firsttry.controller;

import com.example.firsttry.entity.User;
import com.example.firsttry.repository.UserRepository;
import jakarta.validation.Valid; // Import validation
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult; // Import error handling
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    // @Valid triggers the rules we wrote in User.java
    // BindingResult captures any errors (like "Age too low")
    public ResponseEntity<?> register(@Valid @RequestBody User user, BindingResult bindingResult) {

        // 1. Check for Validation Errors (Age, Phone, etc.)
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getFieldError().getDefaultMessage());
        }

        // 2. Check for Duplicate Username
        if (userRepository.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body("Username is already taken!");
        }

        // 3. Check for Duplicate Email
        if (userRepository.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest().body("Email is already registered!");
        }

        // 4. Encrypt Password & Save
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody User user) {
        User dbUser = userRepository.findByUsername(user.getUsername())
                .orElse(null);

        if (dbUser == null) {
            return ResponseEntity.status(401).body("User not found");
        }

        if (passwordEncoder.matches(user.getPassword(), dbUser.getPassword())) {
            return ResponseEntity.ok("Login successful");
        } else {
            return ResponseEntity.status(401).body("Wrong password");
        }
    }
}