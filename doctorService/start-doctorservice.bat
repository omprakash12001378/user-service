@echo off
echo ========================================
echo Starting Doctor Service
echo ========================================
echo.
echo Doctor Service will be available at:
echo - Via Gateway: http://localhost:8080/api/doctors
echo - Direct: http://localhost:8083/api/doctors
echo.
echo IMPORTANT: Make sure Eureka Server and Gateway are running first!
echo.
cd /d "%~dp0"
call mvnw.cmd spring-boot:run

