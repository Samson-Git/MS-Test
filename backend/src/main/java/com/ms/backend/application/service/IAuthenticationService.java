package com.ms.backend.application.service;

import com.ms.backend.api.dto.LoginRequest;
import com.ms.backend.api.dto.LoginResponse;

/**
 * Service interface for authentication operations.
 * Defines contracts for authentication-related business logic.
 */
public interface IAuthenticationService {

    /**
     * Authenticate a user with provided credentials and generate JWT token.
     *
     * @param request Login request containing user_id and password
     * @return Login response with JWT token and user information
     * @throws com.ms.backend.infrastructure.exception.UserNotFoundException if user does not exist
     * @throws com.ms.backend.infrastructure.exception.AuthenticationException if credentials are invalid
     */
    LoginResponse authenticate(LoginRequest request);
}
