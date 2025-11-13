@echo off
echo ========================================
echo BuildSmart Project Verification Script
echo ========================================
echo.

echo Checking Java Version...
java -version
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    pause
    exit /b 1
)
echo.

echo Checking Maven Version...
mvn -version
if %errorlevel% neq 0 (
    echo ERROR: Maven is not installed or not in PATH
    pause
    exit /b 1
)
echo.

echo Checking if we're in the correct directory...
if not exist "pom.xml" (
    echo ERROR: pom.xml not found. Please run this script from the project root directory.
    pause
    exit /b 1
)
echo.

echo Verifying Maven dependencies...
mvn dependency:resolve
if %errorlevel% neq 0 (
    echo ERROR: Failed to resolve Maven dependencies
    pause
    exit /b 1
)
echo.

echo Compiling the project...
mvn clean compile
if %errorlevel% neq 0 (
    echo ERROR: Project compilation failed
    pause
    exit /b 1
)
echo.

echo ========================================
echo ✅ All checks passed! Project is ready.
echo ========================================
echo.
echo To run the application:
echo   mvn spring-boot:run
echo.
echo Available modules after startup:
echo   - Finance:     http://localhost:8080/finance.html
echo   - Projects:    http://localhost:8080/projects.html
echo   - HR:          http://localhost:8080/employees.html
echo   - Admin:       http://localhost:8080/admin.html
echo.
pause
