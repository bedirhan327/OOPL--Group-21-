@echo off
rem Double-click this file to start the application in a Windows terminal.
rem Requirements: Java 21+ and a running MySQL server with cmpe343_ecommerce.
title CMPE343 E-Commerce - Group 21
cd /d "%~dp0"

set "JAR=ECommerceProject.jar"
if not exist "%JAR%" set "JAR=target\ECommerceProject.jar"

if not exist "%JAR%" (
    echo Runnable jar not found. Building it with Maven...
    call mvn -q package -DskipTests
    if errorlevel 1 (
        echo.
        echo Build failed. Install Maven or build the project in your IDE
        echo with "mvn package", then run this file again.
        pause
        exit /b 1
    )
)

java -jar "%JAR%"
echo.
pause
