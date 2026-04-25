package com.ms.backend.application.service;

import com.ms.backend.api.dto.LoginRequest;
import com.ms.backend.api.dto.LoginResponse;
import com.ms.backend.domain.user.User;
import com.ms.backend.domain.user.UserRepository;
import com.ms.backend.infrastructure.exception.AuthenticationException;
import com.ms.backend.infrastructure.exception.UserNotFoundException;
import com.ms.backend.infrastructure.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Authentication service implementation.
 * Handles user authentication and JWT token generation.
 * 
 * SOLID Principles:
 * - Single Responsibility: Only handles authentication logic
 * - Open/Closed: Can be extended without modification
 * - Liskov Substitution: Implements IAuthenticationService interface
 * - Interface Segregation: Depends on specific interfaces
 * - Dependency Inversion: Depends on abstractions (repository, encoder, jwt)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService implements IAuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Value("${jwt.expiration:86400000}")
    private long jwtExpiration;

    /**
     * Authenticates a user with the provided credentials.
     * 
     * @param request Login request with user_id and password
     * @return LoginResponse with JWT token
     * @throws UserNotFoundException if user does not exist
     * @throws AuthenticationException if password is incorrect
     */
    @Override
    public LoginResponse authenticate(LoginRequest request) {
        log.info("Attempting authentication for user: {}", request.getUserId());

        User user = userRepository.findByUserId(request.getUserId())
            .orElseThrow(() -> {
                log.warn("Authentication failed: user not found - {}", request.getUserId());
                return new UserNotFoundException(request.getUserId());
            });

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Authentication failed: invalid credentials for user - {}", request.getUserId());
            throw new AuthenticationException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getUserId());
        log.info("Authentication successful for user: {}", request.getUserId());

        return LoginResponse.builder()
            .userId(user.getUserId())
            .name(user.getName())
            .accessToken(token)
            .tokenType("Bearer")
            .expiresIn(jwtExpiration / 1000)  // Convert to seconds
            .build();
    }
}
