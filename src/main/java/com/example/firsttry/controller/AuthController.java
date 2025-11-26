package com.example.firsttry.controller;

import com.example.firsttry.dto.ApiResponse;
import com.example.firsttry.entity.User;
import com.example.firsttry.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody User user, BindingResult bindingResult) {

        // 1. Validation Errors (e.g., Age < 18, Bad Email)
        if (bindingResult.hasErrors()) {
            // Get the first error message from the list
            String errorMsg = bindingResult.getFieldError().getDefaultMessage();
            return ResponseEntity.badRequest().body(new ApiResponse(errorMsg, false));
        }

        // 2. Check for Duplicate Username
        if (userRepository.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body(new ApiResponse("Username is already taken!", false));
        }

        // 3. Check for Duplicate Email
        if (userRepository.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest().body(new ApiResponse("Email is already registered!", false));
        }

        // 4. Encrypt Password & Save
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        return ResponseEntity.ok(new ApiResponse("User registered successfully", true));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody User user) {
        User dbUser = userRepository.findByUsername(user.getUsername())
                .orElse(null);

        if (dbUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("User not found", false));
        }

        if (passwordEncoder.matches(user.getPassword(), dbUser.getPassword())) {
            return ResponseEntity.ok(new ApiResponse("Login successful", true));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("Wrong password", false));
        }
    }
}