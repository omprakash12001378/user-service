#!/bin/bash
# Validation script for User Service
# Run this to verify all components are in place

echo "========================================="
echo "User Service Validation Script"
echo "========================================="
echo ""

# Color codes
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check Java files count
echo "1. Checking Java files..."
JAVA_COUNT=$(find src/main/java -name "*.java" | wc -l)
if [ $JAVA_COUNT -eq 35 ]; then
    echo -e "${GREEN}✓${NC} All 35 Java files present"
else
    echo -e "${RED}✗${NC} Expected 35 Java files, found $JAVA_COUNT"
fi

# Check key directories
echo ""
echo "2. Checking directory structure..."
DIRS=("config" "controller" "dto" "entity" "exception" "repository" "security" "service" "util")
for DIR in "${DIRS[@]}"; do
    if [ -d "src/main/java/com/hcs/userservice/$DIR" ]; then
        echo -e "${GREEN}✓${NC} $DIR directory exists"
    else
        echo -e "${RED}✗${NC} $DIR directory missing"
    fi
done

# Check critical files
echo ""
echo "3. Checking critical files..."
FILES=(
    "pom.xml"
    "src/main/resources/application.yaml"
    "README.md"
    "SETUP_GUIDE.md"
    "PROJECT_STRUCTURE.md"
    "IMPLEMENTATION_SUMMARY.md"
    "UserService_Postman_Collection.json"
)
for FILE in "${FILES[@]}"; do
    if [ -f "$FILE" ]; then
        echo -e "${GREEN}✓${NC} $FILE exists"
    else
        echo -e "${RED}✗${NC} $FILE missing"
    fi
done

# Check entities
echo ""
echo "4. Checking entity files..."
ENTITIES=("User" "Role" "RoleName" "Permission")
for ENTITY in "${ENTITIES[@]}"; do
    if [ -f "src/main/java/com/hcs/userservice/entity/$ENTITY.java" ]; then
        echo -e "${GREEN}✓${NC} $ENTITY entity exists"
    else
        echo -e "${RED}✗${NC} $ENTITY entity missing"
    fi
done

# Check controllers
echo ""
echo "5. Checking controllers..."
CONTROLLERS=("AuthController" "UserController")
for CONTROLLER in "${CONTROLLERS[@]}"; do
    if [ -f "src/main/java/com/hcs/userservice/controller/$CONTROLLER.java" ]; then
        echo -e "${GREEN}✓${NC} $CONTROLLER exists"
    else
        echo -e "${RED}✗${NC} $CONTROLLER missing"
    fi
done

# Check security components
echo ""
echo "6. Checking security components..."
SECURITY=(
    "JwtTokenProvider"
    "JwtAuthenticationFilter"
    "JwtAuthenticationEntryPoint"
    "CustomUserDetailsService"
    "UserPrincipal"
    "UserSecurityHelper"
)
for SEC in "${SECURITY[@]}"; do
    if [ -f "src/main/java/com/hcs/userservice/security/$SEC.java" ]; then
        echo -e "${GREEN}✓${NC} $SEC exists"
    else
        echo -e "${RED}✗${NC} $SEC missing"
    fi
done

echo ""
echo "========================================="
echo "Validation Complete!"
echo "========================================="
echo ""
echo -e "${YELLOW}Next Steps:${NC}"
echo "1. Ensure MySQL is running"
echo "2. Create database: CREATE DATABASE hcs_user_db;"
echo "3. Build: mvn clean install -DskipTests"
echo "4. Run: mvn spring-boot:run"
echo "5. Test: curl http://localhost:8081/api/users/actuator/health"
echo ""

