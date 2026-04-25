package com.ms.backend.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for login request.
 * Contains user credentials for authentication.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Login request payload")
public class LoginRequest {

    @JsonProperty("user_id")
    @NotBlank(message = "User ID is required")
    @Schema(description = "Unique user identifier", example = "u1")
    private String userId;

    @NotBlank(message = "Password is required")
    @Schema(description = "User password", example = "alice123")
    private String password;
}
