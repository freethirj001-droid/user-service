package com.expensetracker.userservice.controller;

import com.expensetracker.userservice.entity.User;
import com.expensetracker.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepository;

    // Protected endpoint: requires a valid Authorization: Bearer <token> header.
    // The email comes from the JWT that JwtAuthFilter placed into the SecurityContext.
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        String email = (String) authentication.getPrincipal();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(new Object() {
            public final Long id = user.getId();
            public final String name = user.getName();
            public final String email = user.getEmail();
            public final String role = user.getRole();
        });
    }
}
