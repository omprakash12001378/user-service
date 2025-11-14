@echo off
REM Validation script for User Service (Windows)
REM Run this to verify all components are in place

echo =========================================
echo User Service Validation Script
echo =========================================
echo.

REM Check Java files count
echo 1. Checking Java files...
set JAVA_COUNT=0
for /r src\main\java %%f in (*.java) do set /a JAVA_COUNT+=1
if %JAVA_COUNT%==35 (
    echo [OK] All 35 Java files present
) else (
    echo [FAIL] Expected 35 Java files, found %JAVA_COUNT%
)

REM Check key directories
echo.
echo 2. Checking directory structure...
for %%d in (config controller dto entity exception repository security service util) do (
    if exist "src\main\java\com\hcs\userservice\%%d" (
        echo [OK] %%d directory exists
    ) else (
        echo [FAIL] %%d directory missing
    )
)

REM Check critical files
echo.
echo 3. Checking critical files...
for %%f in (pom.xml src\main\resources\application.yaml README.md SETUP_GUIDE.md) do (
    if exist "%%f" (
        echo [OK] %%f exists
    ) else (
        echo [FAIL] %%f missing
    )
)

REM Check entities
echo.
echo 4. Checking entity files...
for %%e in (User Role RoleName Permission) do (
    if exist "src\main\java\com\hcs\userservice\entity\%%e.java" (
        echo [OK] %%e entity exists
    ) else (
        echo [FAIL] %%e entity missing
    )
)

REM Check controllers
echo.
echo 5. Checking controllers...
for %%c in (AuthController UserController) do (
    if exist "src\main\java\com\hcs\userservice\controller\%%c.java" (
        echo [OK] %%c exists
    ) else (
        echo [FAIL] %%c missing
    )
)

REM Check security components
echo.
echo 6. Checking security components...
for %%s in (JwtTokenProvider JwtAuthenticationFilter JwtAuthenticationEntryPoint CustomUserDetailsService UserPrincipal UserSecurityHelper) do (
    if exist "src\main\java\com\hcs\userservice\security\%%s.java" (
        echo [OK] %%s exists
    ) else (
        echo [FAIL] %%s missing
    )
)

echo.
echo =========================================
echo Validation Complete!
echo =========================================
echo.
echo Next Steps:
echo 1. Ensure MySQL is running
echo 2. Create database: CREATE DATABASE hcs_user_db;
echo 3. Build: mvn clean install -DskipTests
echo 4. Run: mvn spring-boot:run
echo 5. Test: curl http://localhost:8081/api/users/actuator/health
echo.
pause

