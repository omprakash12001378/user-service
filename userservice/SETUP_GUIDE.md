# User Service Setup and Testing Guide

## Prerequisites

1. **Java 21** installed
2. **Maven 3.6+** installed
3. **MySQL 8.0+** running on localhost:3306
4. **Postman** or **cURL** for API testing

## Setup Instructions

### Step 1: Create Database

Open MySQL command line or MySQL Workbench and run:

```sql
CREATE DATABASE hcs_user_db;
```

### Step 2: Configure Database Credentials

Edit `src/main/resources/application.yaml` if needed:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/hcs_user_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
    username: root      # Change to your MySQL username
    password: root      # Change to your MySQL password
```

### Step 3: Build the Project

Open terminal in the `backend/userservice` directory and run:

```cmd
mvn clean install -DskipTests
```

This will:
- Download all dependencies
- Compile the project
- Create the JAR file

### Step 4: Run the Application

```cmd
mvn spring-boot:run
```

Or run the JAR file:

```cmd
java -jar target/userservice-0.0.1-SNAPSHOT.jar
```

### Step 5: Verify Application is Running

Check the health endpoint:

```cmd
curl http://localhost:8081/api/users/actuator/health
```

Expected response:
```json
{
  "status": "UP"
}
```

## Testing the API

### 1. Login with Default Admin Account

```cmd
curl -X POST http://localhost:8081/api/users/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"usernameOrEmail\": \"admin\", \"password\": \"Admin@123456\"}"
```

**Save the `accessToken` from the response for subsequent requests.**

### 2. Register a New Patient

```cmd
curl -X POST http://localhost:8081/api/users/auth/register ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"patient1\", \"email\": \"patient1@example.com\", \"password\": \"Patient@123\", \"firstName\": \"John\", \"lastName\": \"Doe\", \"phoneNumber\": \"+1234567890\", \"roles\": [\"ROLE_PATIENT\"]}"
```

### 3. Register a Doctor

```cmd
curl -X POST http://localhost:8081/api/users/auth/register ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"doctor1\", \"email\": \"doctor1@example.com\", \"password\": \"Doctor@123\", \"firstName\": \"Sarah\", \"lastName\": \"Smith\", \"phoneNumber\": \"+1987654321\", \"roles\": [\"ROLE_DOCTOR\"]}"
```

### 4. Get Current User

```cmd
curl -X GET http://localhost:8081/api/users/users/me ^
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

### 5. Get All Users (Admin Only)

```cmd
curl -X GET http://localhost:8081/api/users/users ^
  -H "Authorization: Bearer YOUR_ADMIN_ACCESS_TOKEN"
```

### 6. Update User Profile

```cmd
curl -X PUT http://localhost:8081/api/users/users/USER_ID ^
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"firstName\": \"John\", \"lastName\": \"Doe Updated\", \"phoneNumber\": \"+1234567890\", \"city\": \"New York\"}"
```

### 7. Change Password

```cmd
curl -X POST http://localhost:8081/api/users/users/USER_ID/change-password ^
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"currentPassword\": \"OldPass@123\", \"newPassword\": \"NewPass@123\", \"confirmPassword\": \"NewPass@123\"}"
```

### 8. Refresh Token

```cmd
curl -X POST http://localhost:8081/api/users/auth/refresh ^
  -H "Content-Type: application/json" ^
  -d "{\"refreshToken\": \"YOUR_REFRESH_TOKEN\"}"
```

## Postman Collection

### Environment Variables

Create these variables in Postman:

- `baseUrl`: `http://localhost:8081/api/users`
- `accessToken`: (will be set after login)
- `refreshToken`: (will be set after login)

### Sample Postman Requests

#### 1. Login

```
POST {{baseUrl}}/auth/login
Body (JSON):
{
  "usernameOrEmail": "admin",
  "password": "Admin@123456"
}

Test Script:
pm.environment.set("accessToken", pm.response.json().data.accessToken);
pm.environment.set("refreshToken", pm.response.json().data.refreshToken);
```

#### 2. Get Current User

```
GET {{baseUrl}}/users/me
Headers:
Authorization: Bearer {{accessToken}}
```

## Expected Database Schema

After running the application, these tables will be created:

1. **users** - User accounts
2. **roles** - System roles
3. **permissions** - Granular permissions
4. **user_roles** - User-Role many-to-many
5. **role_permissions** - Role-Permission many-to-many

## Default Data Created

### Roles Created:
- ROLE_SUPER_ADMIN
- ROLE_ADMIN
- ROLE_DOCTOR
- ROLE_NURSE
- ROLE_PATIENT
- ROLE_RECEPTIONIST
- ROLE_PHARMACIST
- ROLE_LAB_TECHNICIAN
- ROLE_RADIOLOGIST
- ROLE_ACCOUNTANT

### Permissions Created:
- USER_CREATE, USER_READ, USER_UPDATE, USER_DELETE
- PATIENT_CREATE, PATIENT_READ, PATIENT_UPDATE, PATIENT_DELETE
- DOCTOR_CREATE, DOCTOR_READ, DOCTOR_UPDATE, DOCTOR_DELETE
- APPOINTMENT_CREATE, APPOINTMENT_READ, APPOINTMENT_UPDATE, APPOINTMENT_DELETE
- REPORT_CREATE, REPORT_READ, REPORT_UPDATE, REPORT_DELETE

### Default Admin User:
- Username: `admin`
- Email: `admin@healthcare.com`
- Password: `Admin@123456`
- Role: ROLE_SUPER_ADMIN

## Troubleshooting

### Issue: Cannot connect to database

**Solution:**
1. Verify MySQL is running
2. Check database credentials in `application.yaml`
3. Ensure database `hcs_user_db` exists

### Issue: Port 8081 already in use

**Solution:**
Change port in `application.yaml`:
```yaml
server:
  port: 8082  # or any available port
```

### Issue: Lombok annotations not recognized

**Solution:**
1. Enable annotation processing in your IDE
2. For IntelliJ IDEA: Settings → Build → Compiler → Annotation Processors → Enable annotation processing
3. Install Lombok plugin for your IDE

### Issue: JWT token invalid

**Solution:**
1. Ensure you're using the correct token format: `Bearer YOUR_TOKEN`
2. Check if token has expired (24 hours for access token)
3. Use refresh token to get a new access token

## Security Notes

1. **Change default admin password immediately in production**
2. **Use environment variables for sensitive data (JWT secret, DB credentials)**
3. **Enable HTTPS in production**
4. **Implement rate limiting for production**
5. **Use a strong JWT secret (at least 256 bits)**

## Production Configuration

For production, update `application.yaml`:

```yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  
  jpa:
    hibernate:
      ddl-auto: validate  # Never use 'update' in production
    show-sql: false

jwt:
  secret: ${JWT_SECRET}  # Use environment variable
  expiration: 3600000    # 1 hour
  refresh-expiration: 86400000  # 24 hours

logging:
  level:
    com.hcs.userservice: INFO
    org.springframework.security: WARN
```

## API Response Format

### Success Response:
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... }
}
```

### Error Response:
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

## Next Steps

1. ✅ User Service is complete
2. Integrate with API Gateway
3. Connect with Doctor Service
4. Connect with Patient Service
5. Connect with Appointment Service
6. Implement frontend authentication

## Support

For issues or questions, check:
- Application logs in `logs/userservice.log`
- Database tables for data verification
- JWT token validity and structure

