# 🚀 Quick Start - User Service After Fix

## ✅ **Issue Resolved**

The `detached entity passed to persist` error has been fixed by removing `CascadeType.PERSIST` from the Role-Permission relationship.

---

## 📋 **Start User Service - Step by Step**

### **Step 1: Ensure MySQL is Running**

```bash
# Check MySQL service
# Windows: Services → MySQL80 → Status: Running

# Test connection
mysql -u root -p
# Enter password: Prakash@1

# Verify database exists (will be created if not)
SHOW DATABASES LIKE 'hcs_user_db';
```

### **Step 2: Build the Service**

```bash
cd D:\Health_care_system\backend\userservice

# Clean build (removes old compiled files)
mvn clean package -DskipTests
```

**Expected output:**
```
[INFO] BUILD SUCCESS
[INFO] Total time:  15.234 s
```

### **Step 3: Start the Service**

```bash
# Start User Service
mvn spring-boot:run
```

**Watch for these log messages:**

```
✅ Initializing default data...
✅ Initializing permissions...
✅ Created permission: USER_CREATE
✅ Created permission: USER_READ
... (20 permissions total)
✅ Initializing roles...
✅ Created role: ROLE_SUPER_ADMIN
✅ Created role: ROLE_ADMIN
✅ Created role: ROLE_DOCTOR
... (10 roles total)
✅ Initializing admin user...
✅ Admin user created successfully
✅ Username: admin
✅ Password: Admin@123456
✅ Data initialization completed
✅ Started UserserviceApplication in X.XXX seconds (JVM running for X.XXX)
```

### **Step 4: Verify Service is Running**

**Open new terminal:**

```bash
# Check port 8084 is listening
netstat -an | findstr 8084

# Expected: TCP    0.0.0.0:8084    LISTENING
```

**Health Check:**

```bash
# Using curl (if installed)
curl http://localhost:8084/actuator/health

# Expected response:
# {"status":"UP"}
```

**Or open in browser:**
```
http://localhost:8084/actuator/health
```

---

## 🧪 **Test the Service**

### **Test 1: Login API**

```bash
# Windows PowerShell
Invoke-RestMethod -Uri "http://localhost:8084/api/users/auth/login" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{"username":"admin","password":"Admin@123456"}'
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "username": "admin",
    "email": "admin@healthcare.com",
    "firstName": "System",
    "lastName": "Administrator",
    "roles": [
      {
        "id": "...",
        "name": "ROLE_SUPER_ADMIN"
      }
    ]
  }
}
```

### **Test 2: Register New User**

```bash
Invoke-RestMethod -Uri "http://localhost:8084/api/users/auth/register" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{
    "username": "john.doe",
    "email": "john@example.com",
    "password": "Test@123456",
    "firstName": "John",
    "lastName": "Doe",
    "phoneNumber": "+1234567890",
    "roles": ["ROLE_PATIENT"]
  }'
```

---

## 🌐 **Start Other Services**

Once User Service is running, start other services:

### **Terminal 1: Eureka Server (Service Registry)**
```bash
cd D:\Health_care_system\backend\server
mvn spring-boot:run

# Wait for: "Started EurekaServerApplication"
# Dashboard: http://localhost:8761
```

### **Terminal 2: API Gateway**
```bash
cd D:\Health_care_system\backend\gateway
mvn spring-boot:run

# Wait for: "Started GatewayApplication"
# Port: 8080
```

### **Terminal 3: User Service (Already Running)**
```bash
# Already started above
# Port: 8084
```

### **Terminal 4: Patient Service**
```bash
cd D:\Health_care_system\backend\patientService
mvn spring-boot:run

# Port: 8082
```

### **Terminal 5: Doctor Service**
```bash
cd D:\Health_care_system\backend\doctorService
mvn spring-boot:run

# Port: 8083
```

### **Terminal 6: Appointment Service**
```bash
cd D:\Health_care_system\backend\appointmentService
mvn spring-boot:run

# Port: 8085
```

### **Terminal 7: Frontend**
```bash
cd D:\Health_care_system\frontend
npm start

# Opens: http://localhost:3000
```

---

## 📊 **Check Eureka Dashboard**

**Open:** http://localhost:8761

**Should see all services registered:**
- USERSERVICE
- PATIENTSERVICE
- DOCTORSERVICE
- APPOINTMENTSERVICE
- API-GATEWAY

---

## 🔐 **Default Login Credentials**

```
Username: admin
Password: Admin@123456
Email: admin@healthcare.com
Role: ROLE_SUPER_ADMIN
```

**Important:** Change password after first login!

---

## 🐛 **Troubleshooting**

### **Issue 1: Port 8084 already in use**

```bash
# Find process using port 8084
netstat -ano | findstr :8084

# Kill process (replace PID)
taskkill /PID <PID> /F

# Or change port in application.yaml:
# server.port: 8094
```

### **Issue 2: Cannot connect to MySQL**

```bash
# Check MySQL is running
# Services → MySQL80 → Start

# Verify credentials in application.yaml:
# username: root
# password: Prakash@1
```

### **Issue 3: Permissions still not created**

```sql
-- Connect to MySQL
mysql -u root -p

-- Check if data exists
USE hcs_user_db;
SELECT COUNT(*) FROM permissions;
SELECT COUNT(*) FROM roles;
SELECT COUNT(*) FROM users;

-- If empty, data wasn't initialized
-- Check logs for errors
```

### **Issue 4: Admin user exists but wrong password**

```sql
-- Reset admin password
USE hcs_user_db;

UPDATE users 
SET password = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'
WHERE username = 'admin';
-- Password reset to: Admin@123456
```

---

## ✅ **Success Checklist**

- [ ] MySQL running
- [ ] User Service builds successfully
- [ ] Service starts without errors
- [ ] Permissions created (20 total)
- [ ] Roles created (10 total)
- [ ] Admin user created
- [ ] Health check passes
- [ ] Can login with admin credentials
- [ ] Service registered in Eureka
- [ ] Frontend can authenticate

---

## 🎯 **What's Next?**

1. **Start all microservices** (Eureka, Gateway, Patient, Doctor, Appointment)
2. **Test frontend login** with admin credentials
3. **Verify role-based dashboards** work correctly
4. **Deploy to AWS** using the deployment guide

---

**Status:** ✅ Ready to Run  
**Last Updated:** November 13, 2025

