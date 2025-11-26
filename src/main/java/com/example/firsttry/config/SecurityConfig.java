package com.example.firsttry.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Disable protection for this simple demo
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**", "/index.html", "/", "/h2-console/**").permitAll() // Allow these pages
                        .anyRequest().authenticated() // Lock everything else
                )
                .headers(headers -> headers.frameOptions(frame -> frame.disable())); // Allow H2 console to display

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // This encrypts passwords so they aren't readable in the DB
    }
}