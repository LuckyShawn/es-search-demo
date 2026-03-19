@echo off
setlocal

set MAVEN_VERSION=3.9.6
set MAVEN_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip

echo ============================================
echo   ES Search Demo - Quick Start
echo ============================================
echo.
echo Prerequisites:
echo   - Java 17+ (current: java -version)
echo   - Docker + Docker Compose
echo   - Maven 3.8+
echo.

REM Step 1: Start Elasticsearch + Kibana
echo [Step 1] Starting Elasticsearch and Kibana...
cd docker
docker compose up -d --build
cd ..
echo Waiting for Elasticsearch to be ready...
:wait_es
timeout /t 5 /nobreak >nul
curl -s http://localhost:9200/_cluster/health >nul 2>&1
if errorlevel 1 goto wait_es
echo Elasticsearch is ready!
echo.

REM Step 2: Build and run the application
echo [Step 2] Building the application...
call mvn clean package -DskipTests
echo.

echo [Step 3] Starting the application...
call mvn spring-boot:run
