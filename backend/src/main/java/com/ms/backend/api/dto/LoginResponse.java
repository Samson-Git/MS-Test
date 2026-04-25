package com.ms.backend.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for login response.
 * Contains authentication token and user information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Login response with JWT token")
public class LoginResponse {

    @JsonProperty("user_id")
    @Schema(description = "Authenticated user ID", example = "u1")
    private String userId;

    @Schema(description = "User display name", example = "Alice")
    private String name;

    @JsonProperty("access_token")
    @Schema(description = "JWT access token for API authentication")
    private String accessToken;

    @JsonProperty("token_type")
    @Schema(description = "Token type", example = "Bearer")
    private String tokenType;

    @JsonProperty("expires_in")
    @Schema(description = "Token expiration time in seconds", example = "86400")
    private Long expiresIn;
}
