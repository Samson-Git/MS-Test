package com.ms.backend.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Base service class providing common functionality for all services.
 * Ensures consistent service behavior across the application.
 * 
 * Follows Single Responsibility Principle:
 * - Only provides logging and common service utilities
 * - Specific business logic is implemented in subclasses
 */
@Service
@RequiredArgsConstructor
@Slf4j
public abstract class BaseService {

    /**
     * Log service operation initiation.
     */
    protected void logOperationStart(String operation, String... details) {
        if (details.length > 0) {
            log.info("Starting operation: {} - {}", operation, String.join(", ", details));
        } else {
            log.info("Starting operation: {}", operation);
        }
    }

    /**
     * Log service operation completion.
     */
    protected void logOperationComplete(String operation, String... details) {
        if (details.length > 0) {
            log.info("Completed operation: {} - {}", operation, String.join(", ", details));
        } else {
            log.info("Completed operation: {}", operation);
        }
    }

    /**
     * Log service operation failure.
     */
    protected void logOperationError(String operation, String errorMessage) {
        log.error("Operation failed: {} - {}", operation, errorMessage);
    }
}
