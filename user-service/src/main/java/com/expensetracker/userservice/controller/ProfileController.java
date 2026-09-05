package com.expensetracker.userservice.controller;

import com.expensetracker.common.security.SecuritySupport;
import com.expensetracker.common.security.UserPrincipal;
import com.expensetracker.userservice.dto.UpdateProfileRequest;
import com.expensetracker.userservice.dto.UserResponse;
import com.expensetracker.userservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class ProfileController {

    private final AuthService authService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser() {
        UserPrincipal principal = SecuritySupport.currentUser();
        return ResponseEntity.ok(authService.getProfile(principal.getEmail()));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateCurrentUser(@Valid @RequestBody UpdateProfileRequest request) {
        UserPrincipal principal = SecuritySupport.currentUser();
        return ResponseEntity.ok(authService.updateProfile(principal.getEmail(), request));
    }
}
