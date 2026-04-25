# Layered Architecture Documentation

## Architecture Overview

This backend follows a **clean, layered architecture** with clear separation of concerns. Each layer has a specific responsibility and communicates through well-defined interfaces.

```
┌─────────────────────────────────────────────────────────────┐
│                    REST API (Client Layer)                  │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│  Controller Layer (HTTP Request/Response Handling)          │
│  ├── AuthenticationController (thin, no business logic)     │
│  └── Delegates to Service Layer via Interfaces             │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│  Service Layer (Business Logic)                             │
│  ├── IAuthenticationService (interface)                    │
│  ├── AuthenticationService (implementation)                │
│  └── BaseService (common utilities)                        │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│  Repository Layer (Data Access)                             │
│  ├── UserRepository (Spring Data JPA)                      │
│  └── Abstracts database operations                         │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│  Domain Layer (Entities & Business Rules)                   │
│  ├── User (JPA Entity)                                      │
│  └── UserInitializationService (startup logic)             │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│  Infrastructure Layer (Cross-cutting Concerns)              │
│  ├── Security (JWT, Authentication, CORS)                  │
│  ├── Exception Handling (Global exception handler)         │
│  ├── Configuration (Database, Jackson, OpenAPI)            │
│  └── Mappers (DTO ↔ Entity conversion)                     │
└─────────────────────────────────────────────────────────────┘
```

## Package Structure

```
com.ms.backend
├── api/
│   ├── controller/                 # REST Controllers (thin layer)
│   │   └── AuthenticationController
│   ├── dto/                        # Data Transfer Objects
│   │   ├── LoginRequest
│   │   ├── LoginResponse
│   │   └── UserDto
│   └── mapper/                     # DTO ↔ Entity Mappers
│       └── UserMapper
│
├── application/
│   └── service/                    # Business Logic (thick layer)
│       ├── IAuthenticationService  # Interface
│       ├── AuthenticationService   # Implementation
│       └── BaseService             # Abstract base class
│
├── domain/
│   └── user/                       # User domain model
│       ├── User                    # JPA Entity
│       ├── UserRepository          # Spring Data JPA
│       └── UserInitializationService
│
└── infrastructure/
    ├── config/                     # Configuration Classes
    │   ├── CorsConfig
    │   ├── JacksonConfig
    │   └── OpenApiConfig
    ├── exception/                  # Exception Handling
    │   ├── ApplicationException
    │   ├── UserNotFoundException
    │   ├── AuthenticationException
    │   ├── ErrorResponse
    │   └── GlobalExceptionHandler
    └── security/                   # Security Configuration
        ├── JwtUtil
        ├── JwtAuthenticationFilter
        ├── CustomUserDetailsService
        └── SecurityConfig
```

## Layer Responsibilities

### 1. Controller Layer (HTTP/REST)

**Purpose**: Handle HTTP requests and responses only

**Principles**:
- **THIN CONTROLLERS**: Minimal logic, only HTTP handling
- Forward all business logic to services
- Validate request input
- Format responses
- Handle HTTP status codes

**Example**: `AuthenticationController`
```java
@PostMapping("/login")
public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
    LoginResponse response = authenticationService.authenticate(request);
    return new ResponseEntity<>(response, HttpStatus.OK);
}
```

### 2. Service Layer (Business Logic)

**Purpose**: Implement all business logic and domain rules

**Principles**:
- **THICK SERVICES**: Contains the core application logic
- Independent of HTTP, database implementations
- Uses dependency injection for collaborators
- Implements service interfaces
- Handles exceptions and logging
- Transaction management

**Interfaces**:
- Define contracts for implementation
- Enable loose coupling and testing
- Follow Interface Segregation Principle

**Example**: `IAuthenticationService`
```java
public interface IAuthenticationService {
    LoginResponse authenticate(LoginRequest request);
}
```

### 3. Repository Layer (Data Access)

**Purpose**: Handle all database operations

**Principles**:
- Spring Data JPA repositories
- Abstracts database implementation
- Provides query methods
- Handles transactions

**Example**: `UserRepository`
```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUserId(String userId);
    boolean existsByUserId(String userId);
}
```

### 4. Domain Layer (Business Models)

**Purpose**: Define entities and domain logic

**Principles**:
- JPA entities represent database tables
- Include timestamp tracking (createdAt, updatedAt)
- Use @PrePersist, @PreUpdate for lifecycle hooks
- Encapsulate domain rules

**Example**: `User`
```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String userId;
    // ...
}
```

### 5. Infrastructure Layer (Cross-cutting Concerns)

**Purpose**: Provide infrastructure services and configurations

**Sub-layers**:

#### a. Security
- JWT token generation and validation
- Password encoding (BCrypt)
- Authentication filters
- CORS configuration

#### b. Exception Handling
- Custom exceptions for different error scenarios
- Global exception handler
- Standard error response format

#### c. Configuration
- Database configuration
- Jackson JSON configuration
- OpenAPI/Swagger configuration

#### d. Mappers
- Convert between entities and DTOs
- Prevent exposing sensitive fields
- Centralize transformation logic

## SOLID Principles Implementation

### Single Responsibility Principle (SRP)
Each class has one reason to change:
- `AuthenticationService`: Only handles authentication
- `UserMapper`: Only converts User ↔ UserDto
- `JwtUtil`: Only JWT operations
- `GlobalExceptionHandler`: Only exception handling

### Open/Closed Principle (OCP)
Classes are open for extension, closed for modification:
- `IAuthenticationService`: New implementations can extend without modifying existing code
- `BaseService`: Common logic can be extended by subclasses
- Exception hierarchy allows adding new exception types

### Liskov Substitution Principle (LSP)
Subtypes are substitutable for their base types:
- `AuthenticationService` implements `IAuthenticationService`
- Custom exceptions extend `ApplicationException`
- Services extend `BaseService`

### Interface Segregation Principle (ISP)
Clients depend only on specific interfaces:
- `IAuthenticationService` contains only authentication methods
- Services don't expose internal implementation details
- Controllers depend on service interfaces, not implementations

### Dependency Inversion Principle (DIP)
Depend on abstractions, not concrete implementations:
- Controllers depend on `IAuthenticationService` (interface)
- Services depend on repository interfaces
- Configuration is injected via constructors

## Data Transfer Object (DTO) Pattern

**Why DTOs?**
- Prevent exposing sensitive entity fields
- Decouple API contracts from database schema
- Provide flexible request/response formats
- Add API-specific validation

**DTO Flow**:
```
HTTP Request → Controller → Mapper → Service → Repository → Entity
Entity → Repository → Mapper → DTO → Controller → HTTP Response
```

**Example**:
```java
// Entity includes password_hash (sensitive)
User entity = new User();
entity.setPasswordHash(bcrypt.encode("secret"));

// DTO excludes sensitive fields
UserDto dto = userMapper.toDto(entity);  // Only userId, name
```

## Exception Handling Strategy

**Layered Exception Handling**:

1. **Domain Layer**: Throws `ApplicationException` subtypes
   ```java
   throw new UserNotFoundException(userId);
   ```

2. **Service Layer**: Catches and re-throws with context
   ```java
   try {
       // business logic
   } catch (Exception e) {
       throw new AuthenticationException("Login failed", e);
   }
   ```

3. **Controller Layer**: Lets exceptions propagate
   ```java
   // No catch blocks - handled by GlobalExceptionHandler
   LoginResponse response = authenticationService.authenticate(request);
   ```

4. **Infrastructure Layer**: `GlobalExceptionHandler` converts to HTTP responses
   ```java
   @ExceptionHandler(UserNotFoundException.class)
   public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex) {
       return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
   }
   ```

## Configuration Best Practices

### 1. CorsConfig
Enables cross-origin requests for API consumption by frontend

### 2. JacksonConfig
Configures JSON serialization (exclude nulls, etc.)

### 3. OpenApiConfig
Provides Swagger/OpenAPI documentation

### 4. SecurityConfig
Configures JWT authentication, password encoding, CSRF protection

## Testing Strategy

### Unit Tests
- Test services in isolation
- Mock repositories
- Mock external dependencies

### Integration Tests
- Test controller → service → repository flow
- Use test database (H2)
- Verify HTTP status codes

### Example:
```java
@SpringBootTest
public class AuthenticationServiceTest {
    
    @MockBean
    UserRepository userRepository;
    
    @Autowired
    AuthenticationService authenticationService;
    
    @Test
    public void testAuthenticateSuccess() {
        // Arrange
        User user = new User();
        user.setUserId("u1");
        user.setPasswordHash(passwordEncoder.encode("alice123"));
        when(userRepository.findByUserId("u1")).thenReturn(Optional.of(user));
        
        // Act
        LoginResponse response = authenticationService.authenticate(loginRequest);
        
        // Assert
        assertNotNull(response.getAccessToken());
    }
}
```

## Ready for Future Features

### WebSocket Integration
- Services are stateless and independent of HTTP
- Can be easily adapted for WebSocket messaging
- Order updates can be sent via WebSocket to connected clients

### Real-time Order Matching
- Service layer can be extracted to handle matching logic
- Can run as separate service or in same application
- Exception handling and logging already in place

### Caching Layer
- Can add caching layer between controller and service
- Repositories can be wrapped with cache abstraction
- Configuration-based cache strategies

### Event-Driven Architecture
- Services can publish domain events
- Event listeners can react to order matches
- Audit trail for all operations

## Deployment Considerations

1. **Database Migrations**: Flyway migrations in `db/migration/`
2. **Configuration Management**: Environment variables in `.env`
3. **API Documentation**: Available at `/swagger-ui.html`
4. **Health Checks**: Available at `/actuator/health`
5. **Logging**: All operations logged via SLF4J

## Summary

This architecture provides:
- ✅ Clear separation of concerns
- ✅ SOLID principles compliance
- ✅ Maintainability and testability
- ✅ Scalability for new features
- ✅ Consistent error handling
- ✅ API documentation
- ✅ Security best practices
- ✅ Future-ready for WebSockets and real-time features
