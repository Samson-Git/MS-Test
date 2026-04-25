# Quick Reference: Development Guide

## Project Structure At-a-Glance

```
backend/
├── src/main/java/com/ms/backend/
│   ├── api/controller/         ← HTTP endpoints (THIN)
│   ├── api/dto/                ← Request/Response DTOs
│   ├── api/mapper/             ← Entity ↔ DTO conversion
│   ├── application/service/    ← Business logic (THICK)
│   ├── domain/user/            ← User entity & repository
│   └── infrastructure/
│       ├── config/             ← Application configuration
│       ├── exception/          ← Error handling
│       └── security/           ← JWT & auth
├── src/main/resources/
│   ├── application.properties  ← Configuration
│   └── db/migration/           ← Database migrations (Flyway)
└── pom.xml                      ← Dependencies

```

## Adding a New Feature: Step-by-Step

### Example: Add "Get User Profile" Endpoint

#### 1. Create DTO (if needed)
File: `api/dto/UserProfileResponse.java`
```java
@Data
@Builder
public class UserProfileResponse {
    @JsonProperty("user_id")
    private String userId;
    private String name;
    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}
```

#### 2. Create Service Interface
File: `application/service/IUserService.java`
```java
public interface IUserService {
    UserDto getUserProfile(String userId);
}
```

#### 3. Implement Service
File: `application/service/UserService.java`
```java
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements IUserService {
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    
    @Override
    public UserDto getUserProfile(String userId) {
        User user = userRepository.findByUserId(userId)
            .orElseThrow(() -> new UserNotFoundException(userId));
        return userMapper.toDto(user);
    }
}
```

#### 4. Add Mapper Method (if needed)
File: `api/mapper/UserMapper.java`
```java
public UserProfileResponse toProfileResponse(User user) {
    return UserProfileResponse.builder()
        .userId(user.getUserId())
        .name(user.getName())
        .createdAt(user.getCreatedAt())
        .build();
}
```

#### 5. Add Controller Endpoint
File: `api/controller/UserController.java` (new or existing)
```java
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users")
public class UserController {
    
    private final IUserService userService;
    
    @GetMapping("/{userId}")
    @Operation(summary = "Get user profile")
    public ResponseEntity<UserDto> getUserProfile(
            @PathVariable String userId) {
        UserDto profile = userService.getUserProfile(userId);
        return ResponseEntity.ok(profile);
    }
}
```

#### 6. Write Tests
File: `src/test/java/.../application/service/UserServiceTest.java`
```java
@DisplayName("User Service Tests")
class UserServiceTest {
    @MockBean
    UserRepository userRepository;
    
    @Autowired
    UserService userService;
    
    @Test
    @DisplayName("Should get user profile successfully")
    void testGetUserProfile() {
        // Arrange
        User user = new User();
        user.setUserId("u1");
        user.setName("Alice");
        when(userRepository.findByUserId("u1")).thenReturn(Optional.of(user));
        
        // Act
        UserDto result = userService.getUserProfile("u1");
        
        // Assert
        assertThat(result.getUserId()).isEqualTo("u1");
        assertThat(result.getName()).isEqualTo("Alice");
    }
    
    @Test
    @DisplayName("Should throw exception for non-existent user")
    void testGetUserProfileNotFound() {
        // Arrange
        when(userRepository.findByUserId("invalid")).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(UserNotFoundException.class, 
            () -> userService.getUserProfile("invalid"));
    }
}
```

## Common Patterns

### Exception Handling
```java
// In service: Throw specific exception
throw new UserNotFoundException(userId);

// GlobalExceptionHandler catches it automatically
// Returns: { "status": 404, "error_code": "USER_NOT_FOUND", "message": "..." }
```

### Dependency Injection
```java
@Service
@RequiredArgsConstructor  // Lombok: generates constructor for all final fields
public class MyService {
    private final UserRepository userRepository;  // Injected
    private final PasswordEncoder passwordEncoder; // Injected
}
```

### DTO Mapping
```java
// Service uses mapper
UserDto dto = userMapper.toDto(user);  // Entity → DTO
User entity = userMapper.toEntity(dto); // DTO → Entity
```

### Transaction Management
```java
@Service
@RequiredArgsConstructor
public class OrderService {
    
    @Transactional  // Transaction boundary
    public void placeOrder(Order order) {
        orderRepository.save(order);
        orderBookService.update(order);
        // Both operations in same transaction
    }
}
```

### Logging
```java
@Slf4j  // Lombok: generates logger
@Service
public class MyService {
    
    public void doSomething() {
        log.info("Starting operation");
        log.debug("Debug details: {}", data);
        log.warn("Warning message");
        log.error("Error occurred", exception);
    }
}
```

## Testing Patterns

### Unit Test (Service)
```java
@Test
void testBusinessLogic() {
    // Arrange: Set up test data and mocks
    when(repository.findById(1L)).thenReturn(Optional.of(entity));
    
    // Act: Call the method
    Result result = service.doSomething(1L);
    
    // Assert: Verify the result
    assertThat(result).isNotNull();
    verify(repository).findById(1L);
}
```

### Integration Test (Controller)
```java
@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {
    
    @Autowired
    MockMvc mockMvc;
    
    @Test
    void testLoginEndpoint() throws Exception {
        mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"user_id\": \"u1\", \"password\": \"alice123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.access_token").exists());
    }
}
```

## API Documentation

### Swagger/OpenAPI
- **UI**: http://localhost:8080/swagger-ui.html
- **JSON**: http://localhost:8080/api-docs

### Adding Documentation
```java
@GetMapping("/{userId}")
@Operation(summary = "Get user profile")
@ApiResponse(responseCode = "200", description = "User found")
@ApiResponse(responseCode = "404", description = "User not found")
public ResponseEntity<UserDto> getUserProfile(
        @PathVariable 
        @Parameter(description = "User ID") 
        String userId) {
    // ...
}
```

## Database Migrations

### Creating New Migration
File: `src/main/resources/db/migration/V002__create_orders_table.sql`
```sql
CREATE TABLE orders (
    id SERIAL PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL,
    symbol VARCHAR(10) NOT NULL,
    side VARCHAR(4) NOT NULL,
    quantity DECIMAL(10,2) NOT NULL,
    price DECIMAL(10,4) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);
```

**Note**: Flyway automatically runs migrations on startup in order (V001, V002, etc.)

## Build & Run

### Build Backend
```bash
cd backend
mvn clean package -DskipTests
```

### Run Tests
```bash
mvn test
```

### Run with Docker
```bash
docker-compose up --build
```

### Run Locally (dev)
```bash
mvn spring-boot:run
```

## Configuration

### Environment Variables (.env)
```properties
DB_HOST=localhost
DB_PORT=5432
DB_NAME=ms_test_db
DB_USERNAME=root
DB_PASSWORD=pwd2change
JWT_SECRET=your-secret-key-min-32-chars
JWT_EXPIRATION=86400000
```

### Application Properties
File: `src/main/resources/application.properties`
- Database configuration
- JWT configuration
- OpenAPI configuration
- JPA/Hibernate settings

## Debugging Tips

### Enable SQL Logging
```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### View Application Logs
```bash
docker-compose logs -f backend
```

### Access Database
```bash
docker-compose exec db psql -U root -d ms_test_db
```

### Check Running Services
```bash
docker-compose ps
```

## Common Issues

### "User not found" on login
- ✓ Check user seeding ran: `docker-compose logs backend | grep "Created user"`
- ✓ Check database connection: `docker-compose logs db`

### JWT validation fails
- ✓ Check JWT_SECRET is set and consistent
- ✓ Check token hasn't expired
- ✓ Verify Authorization header format: `Bearer <token>`

### Migration errors
- ✓ Check migration file naming: `V001__description.sql`
- ✓ Check SQL syntax
- ✓ View migration history: `SELECT * FROM flyway_schema_history;`

## Performance Considerations

### Database Queries
- Use repositories for complex queries
- Add indexes for frequently queried fields
- Use pagination for large result sets

### Caching
- Can be added at service layer
- @Cacheable annotation for query results

### Async Processing
- Services are already loosely coupled
- Can be converted to async with @Async

## Security Checklist

- ✓ Passwords hashed with BCrypt
- ✓ JWT tokens used for authentication
- ✓ CORS configured for frontend
- ✓ Sensitive data not in logs
- ✓ HTTPS recommended for production
- ✓ SQL injection prevented (ORM)

## Next Implementation

Ready to add:
1. Order entity and service
2. Product/Symbol entity
3. Order matching engine
4. WebSocket for real-time updates
5. Order book management

---

**Happy coding!** Refer to [ARCHITECTURE.md](ARCHITECTURE.md) for detailed architecture info.
