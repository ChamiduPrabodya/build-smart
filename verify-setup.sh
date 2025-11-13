#!/bin/bash

echo "========================================"
echo "BuildSmart Project Verification Script"
echo "========================================"
echo

echo "Checking Java Version..."
java -version
if [ $? -ne 0 ]; then
    echo "ERROR: Java is not installed or not in PATH"
    exit 1
fi
echo

echo "Checking Maven Version..."
mvn -version
if [ $? -ne 0 ]; then
    echo "ERROR: Maven is not installed or not in PATH"
    exit 1
fi
echo

echo "Checking if we're in the correct directory..."
if [ ! -f "pom.xml" ]; then
    echo "ERROR: pom.xml not found. Please run this script from the project root directory."
    exit 1
fi
echo

echo "Verifying Maven dependencies..."
mvn dependency:resolve
if [ $? -ne 0 ]; then
    echo "ERROR: Failed to resolve Maven dependencies"
    exit 1
fi
echo

echo "Compiling the project..."
mvn clean compile
if [ $? -ne 0 ]; then
    echo "ERROR: Project compilation failed"
    exit 1
fi
echo

echo "========================================"
echo "✅ All checks passed! Project is ready."
echo "========================================"
echo
echo "To run the application:"
echo "  mvn spring-boot:run"
echo
echo "Available modules after startup:"
echo "  - Finance:     http://localhost:8080/finance.html"
echo "  - Projects:    http://localhost:8080/projects.html"
echo "  - HR:          http://localhost:8080/employees.html"
echo "  - Admin:       http://localhost:8080/admin.html"
echo
