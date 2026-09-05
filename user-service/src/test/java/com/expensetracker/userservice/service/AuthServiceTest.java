package com.expensetracker.userservice.service;

import com.expensetracker.common.security.JwtUtil;
import com.expensetracker.userservice.dto.LoginRequest;
import com.expensetracker.userservice.dto.RegisterRequest;
import com.expensetracker.userservice.entity.User;
import com.expensetracker.userservice.exception.AuthException;
import com.expensetracker.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setName("Ada");
        registerRequest.setEmail("ada@example.com");
        registerRequest.setPassword("secret123");
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userRepository.existsByEmail("ada@example.com")).thenReturn(true);
        assertThrows(AuthException.class, () -> authService.register(registerRequest));
    }

    @Test
    void loginSucceedsWithValidPassword() {
        User user = User.builder()
                .id(1L)
                .name("Ada")
                .email("ada@example.com")
                .password("hashed")
                .role("USER")
                .currency("USD")
                .build();
        LoginRequest login = new LoginRequest();
        login.setEmail("ada@example.com");
        login.setPassword("secret123");
        when(userRepository.findByEmail("ada@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "hashed")).thenReturn(true);
        when(jwtUtil.generateToken("ada@example.com", 1L, "USER")).thenReturn("token");

        assertEquals("token", authService.login(login).getToken());
        assertEquals("Ada", authService.login(login).getName());
    }

    @Test
    void registerPersistsUser() {
        when(userRepository.existsByEmail("ada@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(9L);
            return u;
        });
        when(jwtUtil.generateToken("ada@example.com", 9L, "USER")).thenReturn("jwt");
        assertEquals(9L, authService.register(registerRequest).getUserId());
    }
}
