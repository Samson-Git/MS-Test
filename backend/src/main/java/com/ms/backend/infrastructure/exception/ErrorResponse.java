package com.ms.backend.infrastructure.exception;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

/**
 * Standard error response DTO for API errors.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

    private Integer status;

    @JsonProperty("error_code")
    private String errorCode;

    private String message;

    @JsonProperty("timestamp")
    private LocalDateTime timestamp;

    private String path;

    public static ErrorResponse of(HttpStatus status, String errorCode, String message, String path) {
        return ErrorResponse.builder()
            .status(status.value())
            .errorCode(errorCode)
            .message(message)
            .timestamp(LocalDateTime.now())
            .path(path)
            .build();
    }
}
