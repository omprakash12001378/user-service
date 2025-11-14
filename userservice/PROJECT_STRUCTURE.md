# User Service - Complete Project Structure

## Project Overview

Enterprise-level User Service with JWT-based authentication and role-based authorization for Healthcare Management System.

## Technology Stack

- **Framework**: Spring Boot 3.5.7
- **Language**: Java 21
- **Security**: Spring Security + JWT (JJWT 0.12.5)
- **Database**: MySQL 8.0+
- **ORM**: Spring Data JPA / Hibernate
- **Build Tool**: Maven
- **Additional Libraries**:
  - Lombok (Code generation)
  - ModelMapper (DTO mapping)
  - Jakarta Validation (Input validation)
  - BCrypt (Password encryption)

## Complete File Structure

```
userservice/
├── src/
│   ├── main/
│   │   ├── java/com/hcs/userservice/
│   │   │   ├── config/
│   │   │   │   ├── AppConfig.java                    # Application configuration (ModelMapper)
│   │   │   │   ├── DataInitializer.java             # Seed data initialization
│   │   │   │   └── SecurityConfig.java              # Security & JWT configuration
│   │   │   │
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java              # Authentication endpoints
│   │   │   │   └── UserController.java              # User management endpoints
│   │   │   │
│   │   │   ├── dto/
│   │   │   │   ├── LoginRequestDto.java             # Login request DTO
│   │   │   │   ├── LoginResponseDto.java            # Login response with JWT
│   │   │   │   ├── PasswordChangeDto.java           # Password change DTO
│   │   │   │   ├── RefreshTokenRequestDto.java      # Token refresh DTO
│   │   │   │   ├── UserRegistrationDto.java         # User registration DTO
│   │   │   │   ├── UserResponseDto.java             # User response DTO
│   │   │   │   └── UserUpdateDto.java               # User update DTO
│   │   │   │
│   │   │   ├── entity/
│   │   │   │   ├── Permission.java                  # Permission entity (UUID PK)
│   │   │   │   ├── Role.java                        # Role entity (UUID PK)
│   │   │   │   ├── RoleName.java                    # Role name enum
│   │   │   │   └── User.java                        # User entity (UUID PK)
│   │   │   │
│   │   │   ├── exception/
│   │   │   │   ├── ErrorResponse.java               # Standard error response
│   │   │   │   ├── GlobalExceptionHandler.java      # Global exception handler
│   │   │   │   ├── InvalidOperationException.java   # Custom exception
│   │   │   │   ├── ResourceAlreadyExistsException.java
│   │   │   │   └── ResourceNotFoundException.java   # Custom exception
│   │   │   │
│   │   │   ├── repository/
│   │   │   │   ├── PermissionRepository.java        # Permission repository
│   │   │   │   ├── RoleRepository.java              # Role repository
│   │   │   │   └── UserRepository.java              # User repository
│   │   │   │
│   │   │   ├── security/
│   │   │   │   ├── CustomUserDetailsService.java    # UserDetailsService implementation
│   │   │   │   ├── JwtAuthenticationEntryPoint.java # JWT auth entry point
│   │   │   │   ├── JwtAuthenticationFilter.java     # JWT filter
│   │   │   │   ├── JwtTokenProvider.java            # JWT utility class
│   │   │   │   ├── UserPrincipal.java               # UserDetails implementation
│   │   │   │   └── UserSecurityHelper.java          # Security helper methods
│   │   │   │
│   │   │   ├── service/
│   │   │   │   ├── UserService.java                 # User service interface
│   │   │   │   └── impl/
│   │   │   │       └── UserServiceImpl.java         # User service implementation
│   │   │   │
│   │   │   ├── util/
│   │   │   │   ├── ApiResponse.java                 # Generic API response wrapper
│   │   │   │   └── AppUtils.java                    # Utility methods
│   │   │   │
│   │   │   └── UserserviceApplication.java          # Main application class
│   │   │
│   │   └── resources/
│   │       ├── application.yaml                     # Application configuration
│   │       ├── static/
│   │       └── templates/
│   │
│   └── test/
│       └── java/com/hcs/userservice/
│           └── UserserviceApplicationTests.java
│
├── pom.xml                                          # Maven dependencies
├── README.md                                        # Project documentation
├── SETUP_GUIDE.md                                   # Setup instructions
├── UserService_Postman_Collection.json              # Postman API collection
└── mvnw, mvnw.cmd                                   # Maven wrapper
```

## Key Components Description

### 1. Entities (UUID-based)

#### User Entity
- Primary Key: UUID
- Fields: username, email, password (encrypted), profile info
- Relationships: Many-to-Many with Role
- Audit fields: created_at, updated_at
- Version control: Optimistic locking

#### Role Entity
- Primary Key: UUID
- Fields: name (enum), description
- Relationships: Many-to-Many with User and Permission
- Enum values: SUPER_ADMIN, ADMIN, DOCTOR, NURSE, PATIENT, etc.

#### Permission Entity
- Primary Key: UUID
- Fields: name, description, resource, action
- Relationships: Many-to-Many with Role
- Examples: USER_CREATE, PATIENT_READ, APPOINTMENT_UPDATE

### 2. Security Layer

#### JWT Configuration
- Secret key: Configurable via application.yaml
- Access token expiration: 24 hours (configurable)
- Refresh token expiration: 7 days (configurable)
- Algorithm: HS512 (HMAC-SHA512)

#### Authentication Flow
1. User submits credentials → AuthController
2. AuthenticationManager validates credentials
3. JwtTokenProvider generates access & refresh tokens
4. Tokens returned to client
5. Client includes token in Authorization header
6. JwtAuthenticationFilter validates token
7. Sets Authentication in SecurityContext

#### Authorization
- Method-level security with @PreAuthorize
- Role-based access control (RBAC)
- Permission-based fine-grained control
- Custom security expressions (e.g., @userSecurity.isOwner())

### 3. Service Layer

#### UserService Interface
Defines all user management operations:
- Registration and authentication
- User CRUD operations
- Password management
- Account activation/deactivation
- Email verification
- User locking/unlocking

#### UserServiceImpl
Complete implementation with:
- Transaction management
- Validation
- Business logic
- DTO mapping
- Logging

### 4. Controller Layer

#### AuthController
- POST /auth/register - Register new user
- POST /auth/login - Authenticate user
- POST /auth/refresh - Refresh access token
- POST /auth/logout - Logout (client-side)

#### UserController
- GET /users/me - Get current user
- GET /users/{id} - Get user by ID
- GET /users - Get all users (Admin)
- PUT /users/{id} - Update user
- POST /users/{id}/change-password - Change password
- PATCH /users/{id}/activate - Activate user (Admin)
- PATCH /users/{id}/deactivate - Deactivate user (Admin)
- PATCH /users/{id}/lock - Lock user (Admin)
- PATCH /users/{id}/unlock - Unlock user (Admin)
- DELETE /users/{id} - Delete user (Super Admin)

### 5. DTOs (Data Transfer Objects)

All DTOs include:
- Jakarta validation annotations
- Lombok annotations (@Data, @Builder)
- Proper field mapping
- Validation messages

### 6. Exception Handling

Global exception handler manages:
- ResourceNotFoundException → 404
- ResourceAlreadyExistsException → 409
- InvalidOperationException → 400
- MethodArgumentNotValidException → 400 (Validation)
- BadCredentialsException → 401
- AccessDeniedException → 403
- General Exception → 500

### 7. Configuration

#### Security Configuration
- Stateless session management
- CORS configuration
- JWT authentication filter chain
- Public and protected endpoints
- Role-based URL access rules

#### Application Configuration
- Database connection
- JPA settings
- JWT settings
- Server configuration
- Logging configuration

## Database Schema

### Tables Created
1. **users** - Main user table
2. **roles** - System roles
3. **permissions** - Granular permissions
4. **user_roles** - User-Role mapping
5. **role_permissions** - Role-Permission mapping

### Indexes
- users: idx_email, idx_username
- roles: idx_role_name
- permissions: idx_permission_name

### Relationships
- User ↔ Role: Many-to-Many
- Role ↔ Permission: Many-to-Many

## API Response Format

### Success Response
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... }
}
```

### Error Response
```json
{
  "timestamp": "2025-11-12T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Error description",
  "path": "/api/users/...",
  "details": ["field: error message"]
}
```

## Security Features

1. ✅ JWT stateless authentication
2. ✅ BCrypt password hashing (strength 12)
3. ✅ Role-based access control
4. ✅ Permission-based authorization
5. ✅ Account locking mechanism
6. ✅ Email verification
7. ✅ Password policy enforcement
8. ✅ Token refresh mechanism
9. ✅ CORS configuration
10. ✅ Method-level security

## Best Practices Implemented

### Code Quality
- ✅ Separation of concerns (layered architecture)
- ✅ Dependency injection
- ✅ Interface-based design
- ✅ DTO pattern for data transfer
- ✅ Builder pattern for object creation
- ✅ Repository pattern for data access

### Security
- ✅ Principle of least privilege
- ✅ Input validation
- ✅ Output sanitization
- ✅ Secure password storage
- ✅ Token-based authentication
- ✅ HTTPS ready

### Performance
- ✅ Optimistic locking
- ✅ Database indexing
- ✅ Lazy loading where appropriate
- ✅ Transaction management
- ✅ Connection pooling (HikariCP)

### Maintainability
- ✅ Clear naming conventions
- ✅ Comprehensive logging
- ✅ Centralized exception handling
- ✅ Configuration externalization
- ✅ Documentation

## Testing

Run the application and test with:
1. Postman collection provided
2. cURL commands in SETUP_GUIDE.md
3. Custom test scripts

## Deployment

### Development
```bash
mvn spring-boot:run
```

### Production
```bash
mvn clean package
java -jar target/userservice-0.0.1-SNAPSHOT.jar
```

### Docker (Future)
```dockerfile
FROM openjdk:21-jdk-slim
COPY target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

## Monitoring & Logging

- Application logs: `logs/userservice.log`
- Health endpoint: `/actuator/health`
- Info endpoint: `/actuator/info`
- Metrics endpoint: `/actuator/metrics`

## Future Enhancements

1. Email verification with OTP
2. Password reset via email
3. Two-factor authentication (2FA)
4. OAuth2/OpenID Connect
5. Redis caching
6. Rate limiting
7. API documentation (Swagger/OpenAPI)
8. Comprehensive unit tests
9. Integration tests
10. Monitoring dashboard

