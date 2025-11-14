# User Service - Healthcare Management System

## Overview
Enterprise-level User Service with JWT-based authentication and role-based authorization for the Healthcare Management System.

## Features

### Core Features
- ✅ UUID-based primary keys for all entities
- ✅ JWT-based authentication and authorization
- ✅ Role-based access control (RBAC)
- ✅ Permission-based fine-grained access control
- ✅ Password encryption using BCrypt
- ✅ Comprehensive validation
- ✅ Global exception handling
- ✅ Entity auditing (created_at, updated_at)
- ✅ Security best practices

### Roles
1. **ROLE_SUPER_ADMIN** - Full system access
2. **ROLE_ADMIN** - Administrative access
3. **ROLE_DOCTOR** - Doctor-specific access
4. **ROLE_NURSE** - Nurse-specific access
5. **ROLE_PATIENT** - Patient-specific access
6. **ROLE_RECEPTIONIST** - Front desk access
7. **ROLE_PHARMACIST** - Pharmacy access
8. **ROLE_LAB_TECHNICIAN** - Laboratory access
9. **ROLE_RADIOLOGIST** - Radiology access
10. **ROLE_ACCOUNTANT** - Financial access

## Technology Stack

- **Java**: 21
- **Spring Boot**: 3.5.7
- **Spring Security**: JWT-based authentication
- **Spring Data JPA**: Database operations
- **MySQL**: Database
- **Lombok**: Reduce boilerplate code
- **ModelMapper**: DTO mapping
- **JJWT**: JWT token generation and validation
- **Bean Validation**: Input validation

## Architecture

```
userservice/
├── config/              # Configuration classes
├── controller/          # REST controllers
├── dto/                 # Data Transfer Objects
├── entity/              # JPA entities
├── exception/           # Custom exceptions and handlers
├── repository/          # JPA repositories
├── security/            # Security configuration and JWT utilities
├── service/             # Business logic
│   └── impl/           # Service implementations
└── util/               # Utility classes
```

## Database Schema

### Users Table
- id (UUID, PK)
- username (unique)
- email (unique)
- password (encrypted)
- first_name, last_name
- phone_number
- date_of_birth
- address, city, state, country, postal_code
- is_active, is_email_verified, is_locked
- failed_login_attempts
- last_login
- password_changed_at
- created_at, updated_at
- version (optimistic locking)

### Roles Table
- id (UUID, PK)
- name (enum, unique)
- description
- is_active
- created_at, updated_at

### Permissions Table
- id (UUID, PK)
- name (unique)
- description
- resource
- action
- is_active
- created_at, updated_at

## API Endpoints

### Authentication Endpoints (Public)

#### Register User
```http
POST /api/users/auth/register
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "SecurePass@123",
  "firstName": "John",
  "lastName": "Doe",
  "phoneNumber": "+1234567890",
  "roles": ["ROLE_PATIENT"]
}
```

#### Login
```http
POST /api/users/auth/login
Content-Type: application/json

{
  "usernameOrEmail": "johndoe",
  "password": "SecurePass@123"
}
```

Response:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "userId": "uuid",
    "username": "johndoe",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
    "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400000,
    "roles": ["ROLE_PATIENT"],
    "permissions": ["APPOINTMENT_CREATE", "APPOINTMENT_READ", "REPORT_READ"]
  }
}
```

#### Refresh Token
```http
POST /api/users/auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9..."
}
```

#### Logout
```http
POST /api/users/auth/logout
Authorization: Bearer {token}
```

### User Management Endpoints (Protected)

#### Get Current User
```http
GET /api/users/users/me
Authorization: Bearer {token}
```

#### Get User by ID
```http
GET /api/users/users/{userId}
Authorization: Bearer {token}
```
Access: Admin/SuperAdmin or Owner

#### Get All Users
```http
GET /api/users/users
Authorization: Bearer {token}
```
Access: Admin/SuperAdmin

#### Get All Active Users
```http
GET /api/users/users/active
Authorization: Bearer {token}
```
Access: Admin/SuperAdmin

#### Update User
```http
PUT /api/users/users/{userId}
Authorization: Bearer {token}
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "newemail@example.com",
  "phoneNumber": "+1234567890",
  "address": "123 Main St",
  "city": "New York",
  "state": "NY",
  "country": "USA",
  "postalCode": "10001"
}
```
Access: Admin/SuperAdmin or Owner

#### Change Password
```http
POST /api/users/users/{userId}/change-password
Authorization: Bearer {token}
Content-Type: application/json

{
  "currentPassword": "OldPass@123",
  "newPassword": "NewPass@123",
  "confirmPassword": "NewPass@123"
}
```
Access: Owner only

#### Deactivate User
```http
PATCH /api/users/users/{userId}/deactivate
Authorization: Bearer {token}
```
Access: Admin/SuperAdmin

#### Activate User
```http
PATCH /api/users/users/{userId}/activate
Authorization: Bearer {token}
```
Access: Admin/SuperAdmin

#### Lock User
```http
PATCH /api/users/users/{userId}/lock
Authorization: Bearer {token}
```
Access: Admin/SuperAdmin

#### Unlock User
```http
PATCH /api/users/users/{userId}/unlock
Authorization: Bearer {token}
```
Access: Admin/SuperAdmin

#### Verify Email
```http
PATCH /api/users/users/{userId}/verify-email
Authorization: Bearer {token}
```
Access: Admin/SuperAdmin

#### Delete User
```http
DELETE /api/users/users/{userId}
Authorization: Bearer {token}
```
Access: SuperAdmin only

## Configuration

### Application Configuration (application.yaml)

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/hcs_user_db
    username: root
    password: root
  
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

server:
  port: 8081
  servlet:
    context-path: /api/users

jwt:
  secret: your-secret-key-here
  expiration: 86400000 # 24 hours
  refresh-expiration: 604800000 # 7 days
```

## Security Features

1. **JWT Authentication**: Stateless authentication using JWT tokens
2. **Password Encryption**: BCrypt with strength 12
3. **Role-Based Access Control**: Method-level security with @PreAuthorize
4. **Permission-Based Access**: Fine-grained permissions for resources
5. **Account Locking**: Automatic locking after failed login attempts
6. **Email Verification**: Email verification before full access
7. **Password Policy**: Strong password requirements
8. **CORS Configuration**: Controlled cross-origin access
9. **Security Headers**: Protection against common vulnerabilities

## Default Credentials

After first run, a default admin user is created:

```
Username: admin
Email: admin@healthcare.com
Password: Admin@123456
```

**⚠️ IMPORTANT: Change the password immediately after first login!**

## Password Requirements

- Minimum 8 characters
- At least one digit
- At least one lowercase letter
- At least one uppercase letter
- At least one special character (@#$%^&+=)

## Error Handling

All errors return a standard error response:

```json
{
  "timestamp": "2025-11-12T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/users/auth/register",
  "details": [
    "password: Password must contain at least one digit"
  ]
}
```

## Running the Application

### Prerequisites
- Java 21+
- MySQL 8.0+
- Maven 3.6+

### Steps

1. **Configure Database**
   ```sql
   CREATE DATABASE hcs_user_db;
   ```

2. **Update application.yaml**
   - Set database credentials
   - Configure JWT secret (use a strong secret in production)

3. **Build and Run**
   ```bash
   cd backend/userservice
   mvn clean install
   mvn spring-boot:run
   ```

4. **Access API**
   - Base URL: http://localhost:8081/api/users
   - Health Check: http://localhost:8081/api/users/actuator/health

## Testing

### Test User Registration
```bash
curl -X POST http://localhost:8081/api/users/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test@123456",
    "firstName": "Test",
    "lastName": "User",
    "roles": ["ROLE_PATIENT"]
  }'
```

### Test Login
```bash
curl -X POST http://localhost:8081/api/users/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "usernameOrEmail": "admin",
    "password": "Admin@123456"
  }'
```

## Best Practices Implemented

1. ✅ **Separation of Concerns**: Clear separation between layers
2. ✅ **DTO Pattern**: Separate DTOs for requests and responses
3. ✅ **Exception Handling**: Global exception handler with custom exceptions
4. ✅ **Validation**: Comprehensive input validation
5. ✅ **Security**: JWT-based stateless authentication
6. ✅ **Logging**: Structured logging with SLF4J
7. ✅ **Transaction Management**: Proper transaction boundaries
8. ✅ **Database Indexing**: Indexes on frequently queried columns
9. ✅ **Optimistic Locking**: Version control for concurrent updates
10. ✅ **Auditing**: Automatic timestamp tracking

## Future Enhancements

- [ ] Email verification with OTP
- [ ] Password reset functionality
- [ ] Two-factor authentication (2FA)
- [ ] OAuth2 integration
- [ ] Rate limiting
- [ ] API documentation with Swagger/OpenAPI
- [ ] Caching with Redis
- [ ] Event-driven architecture with Kafka
- [ ] Monitoring with Prometheus/Grafana

## License

Copyright © 2025 Healthcare Management System

