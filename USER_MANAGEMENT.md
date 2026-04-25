# User Management & Authentication

## Overview

The backend implements a JWT-based authentication system with pre-seeded users to facilitate concurrent trading simulation.

## Database Schema

### Users Table

```sql
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    user_id VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Predefined Users

Four users are automatically seeded on application startup:

| User ID | Name    | Password   |
|---------|---------|-----------|
| u1      | Alice   | alice123  |
| u2      | Bob     | bob123    |
| u3      | Charlie | charlie123|
| u4      | Diana   | diana123  |

## Authentication Flow

### Login Endpoint

**POST** `/api/auth/login`

**Request Body:**
```json
{
  "user_id": "u1",
  "password": "alice123"
}
```

**Response:**
```json
{
  "user_id": "u1",
  "name": "Alice",
  "access_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer",
  "expires_in": 86400
}
```

### Using the Token

Include the JWT token in the `Authorization` header for subsequent requests:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

## Security Features

- **Password Hashing**: BCrypt with cost factor 10
- **JWT Signing**: HS256 with configurable secret key
- **Token Expiration**: 24 hours (86400 seconds) - configurable via `JWT_EXPIRATION`
- **Filter Chain**: Stateless session with JWT authentication filter
- **CORS**: Enabled for all origins

## Configuration

### Environment Variables

```properties
JWT_SECRET=your-super-secret-key-change-in-production-must-be-at-least-32-chars-long-for-hs256
JWT_EXPIRATION=86400000  # milliseconds (24 hours)
```

### Spring Boot Properties

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true
```

## How to Test

### 1. Start the Application

```bash
docker-compose up --build
```

### 2. Login with a predefined user

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "user_id": "u1",
    "password": "alice123"
  }'
```

### 3. Use the token for subsequent requests

```bash
curl -X GET http://localhost:8080/api/protected-endpoint \
  -H "Authorization: Bearer <access_token>"
```

### 4. Simulate Multiple Users

Open multiple browser tabs or terminals and login with different users:
- Tab 1: Login as Alice (u1)
- Tab 2: Login as Bob (u2)
- Tab 3: Login as Charlie (u3)
- Tab 4: Login as Diana (u4)

This allows concurrent trading simulation with different user contexts.

## Database Initialization

### Flyway Migrations

The application uses Flyway for database version control:

- **Migration Location**: `src/main/resources/db/migration/`
- **Current Version**: V001 (Users table creation)

#### V001__create_users_table.sql

Creates the users table with:
- Unique `user_id` index
- Proper timestamp tracking
- Support for BCrypt password hashes

### User Seeding

The `UserInitializationService` runs automatically on application startup:

1. Checks if predefined users exist
2. Creates missing users with BCrypt-hashed passwords
3. Logs creation status

**Key Points:**
- Passwords are never stored in plain text
- Service is idempotent - safe to restart application
- Uses `@EventListener(ApplicationReadyEvent.class)` for startup initialization

## Implementation Details

### Components

1. **User Entity** (`User.java`)
   - JPA entity with timestamp tracking
   - @PrePersist and @PreUpdate annotations

2. **UserRepository** (`UserRepository.java`)
   - Spring Data JPA repository
   - Custom queries: `findByUserId`, `existsByUserId`

3. **UserInitializationService** (`UserInitializationService.java`)
   - Runs on application ready event
   - Seeds predefined users with BCrypt-hashed passwords

4. **JwtUtil** (`JwtUtil.java`)
   - Token generation and validation
   - Uses JJWT library (io.jsonwebtoken)
   - HS256 signing algorithm

5. **AuthenticationService** (`AuthenticationService.java`)
   - Validates credentials
   - Generates JWT tokens
   - Returns user information with token

6. **AuthenticationController** (`AuthenticationController.java`)
   - POST `/api/auth/login` endpoint
   - CORS-enabled for cross-origin requests

7. **JwtAuthenticationFilter** (`JwtAuthenticationFilter.java`)
   - Extracts JWT from Authorization header
   - Validates token on every request
   - Sets Spring Security context

8. **CustomUserDetailsService** (`CustomUserDetailsService.java`)
   - Implements Spring Security's UserDetailsService
   - Loads user details from database

9. **SecurityConfig** (`SecurityConfig.java`)
   - Configures Spring Security
   - Disables CSRF (stateless API)
   - Sets session policy to STATELESS
   - Configures filter chain

## Future Enhancements

- Add refresh token mechanism
- Implement role-based access control (RBAC)
- Add password reset functionality
- Add user registration endpoint
- Implement rate limiting for login attempts
- Add audit logging for authentication events
