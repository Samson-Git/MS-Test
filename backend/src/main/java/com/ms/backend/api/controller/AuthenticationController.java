package com.ms.backend.api.controller;

import com.ms.backend.api.dto.LoginRequest;
import com.ms.backend.api.dto.LoginResponse;
import com.ms.backend.application.service.IAuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication REST Controller.
 * 
 * Handles user authentication endpoints.
 * THIN CONTROLLER: Only handles HTTP request/response conversion.
 * All business logic is delegated to the service layer.
 * 
 * @see IAuthenticationService
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "User authentication endpoints")
public class AuthenticationController {

    private final IAuthenticationService authenticationService;

    /**
     * Login endpoint.
     * Authenticates user and returns JWT token.
     *
     * @param request Login request with user_id and password
     * @return LoginResponse with JWT token
     */
    @PostMapping("/login")
    @Operation(
        summary = "Authenticate user",
        description = "Authenticates a user with provided credentials and returns a JWT token"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Authentication successful",
            content = @Content(schema = @Schema(implementation = LoginResponse.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Invalid credentials"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "User not found"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Internal server error"
        )
    })
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.debug("Received login request for user: {}", request.getUserId());
        
        LoginResponse response = authenticationService.authenticate(request);
        
        log.debug("Login successful for user: {}", request.getUserId());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
