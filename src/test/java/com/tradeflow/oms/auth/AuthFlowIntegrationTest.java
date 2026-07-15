package com.tradeflow.oms.auth;

import com.tradeflow.oms.auth.dto.*;
import com.tradeflow.oms.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class AuthFlowIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    public void setUp() {
        userRepository.deleteAll();
    }

    @Test
    public void testRegisterAndLoginFlow() {
        // 1. Register a new user
        RegisterRequest registerRequest = RegisterRequest.builder()
                .username("newtrader")
                .email("newtrader@tradeflow.com")
                .password("password123")
                .roles(java.util.Set.of("TRADER"))
                .build();

        assertDoesNotThrow(() -> authService.registerUser(registerRequest));

        // Verify user exists in repository
        assertTrue(userRepository.existsByUsername("newtrader"));
        assertTrue(userRepository.existsByEmail("newtrader@tradeflow.com"));

        // Verify password is encrypted in database
        var user = userRepository.findByUsername("newtrader").orElseThrow();
        assertNotEquals("password123", user.getPassword());
        assertTrue(passwordEncoder.matches("password123", user.getPassword()));

        // 2. Try to login
        LoginRequest loginRequest = LoginRequest.builder()
                .username("newtrader")
                .password("password123")
                .build();

        JwtAuthenticationResponse loginResponse = authService.authenticateUser(loginRequest);
        assertNotNull(loginResponse);
        assertNotNull(loginResponse.getAccessToken());
        assertNotNull(loginResponse.getRefreshToken());
        assertEquals("newtrader", loginResponse.getUsername());
        assertEquals("newtrader@tradeflow.com", loginResponse.getEmail());
        assertTrue(loginResponse.getRoles().contains("ROLE_TRADER"));
    }
}
