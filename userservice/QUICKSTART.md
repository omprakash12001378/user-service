# Quick Start Guide - User Service

## Prerequisites Check
- [ ] Java 21 installed (`java -version`)
- [ ] Maven 3.6+ installed (`mvn -version`)
- [ ] MySQL 8.0+ running
- [ ] Port 8081 available

## 5-Minute Setup

### Step 1: Database Setup (1 minute)
```sql
-- Open MySQL command line or Workbench
CREATE DATABASE hcs_user_db;
```

### Step 2: Build Project (2 minutes)
```cmd
cd D:\Health_care_system\backend\userservice
mvn clean install -DskipTests
```

### Step 3: Run Application (1 minute)
```cmd
mvn spring-boot:run
```

**Wait for**: "Started UserserviceApplication in X seconds"

### Step 4: Verify Running (30 seconds)
```cmd
curl http://localhost:8081/api/users/actuator/health
```

**Expected Response:**
```json
{"status":"UP"}
```

### Step 5: Test Login (30 seconds)
```cmd
curl -X POST http://localhost:8081/api/users/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"usernameOrEmail\":\"admin\",\"password\":\"Admin@123456\"}"
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "userId": "...",
    "username": "admin",
    "accessToken": "eyJhbG...",
    "tokenType": "Bearer",
    "roles": ["ROLE_SUPER_ADMIN"]
  }
}
```

## ✅ Success!
If you see the login response with an access token, your User Service is **fully functional**!

## Quick Test - Register a Patient

```cmd
curl -X POST http://localhost:8081/api/users/auth/register ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"testpatient\",\"email\":\"test@example.com\",\"password\":\"Test@123456\",\"firstName\":\"Test\",\"lastName\":\"Patient\",\"roles\":[\"ROLE_PATIENT\"]}"
```

## Import Postman Collection

1. Open Postman
2. Click **Import**
3. Select `UserService_Postman_Collection.json`
4. All 17 API endpoints ready to test!

## Common Issues

### Issue: Port 8081 in use
**Solution**: Change port in `application.yaml`:
```yaml
server:
  port: 8082
```

### Issue: Cannot connect to MySQL
**Solution**: Update credentials in `application.yaml`:
```yaml
spring:
  datasource:
    username: your_mysql_username
    password: your_mysql_password
```

### Issue: Lombok errors in IDE
**Solution**: 
- IntelliJ: Enable annotation processing in Settings
- Install Lombok plugin
- Restart IDE

## What's Next?

1. ✅ User Service is running
2. Change admin password for security
3. Create doctor and patient users
4. Integrate with other microservices
5. Connect with frontend

## Complete Documentation

- **API Documentation**: See `README.md`
- **Detailed Setup**: See `SETUP_GUIDE.md`
- **Architecture**: See `PROJECT_STRUCTURE.md`
- **Summary**: See `IMPLEMENTATION_SUMMARY.md`

## Default Credentials

**Username**: admin  
**Password**: Admin@123456  
**⚠️ Change immediately in production!**

---

**Need Help?** Check the logs at: `logs/userservice.log`

