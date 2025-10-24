@echo off
REM =========================================
REM Docker Compose Restart and Test URL Script
REM =========================================

REM Step 1: Stop and remove containers, networks, and volumes
echo ================================
echo Stopping and removing containers, networks, and volumes...
echo ================================
docker compose -f docker-compose-office.yml down -v

REM Step 2: Build and start containers in detached mode
echo ================================
echo Building and starting containers in detached mode...
echo ================================
docker compose -f docker-compose-office.yml up -d --build

REM Step 3: Show running containers
echo ================================
echo Showing running containers...
echo ================================
docker ps

REM Step 4: Get host IP
echo ================================
echo Detecting host IP for URL generation...
echo ================================
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /R /C:"IPv4 Address"') do (
    set HOST_IP=%%a
)
set HOST_IP=%HOST_IP: =%

REM Step 5: Show test URL
set HOST_PORT=8081
echo ================================
echo Test URL: http://%HOST_IP%:%HOST_PORT%/api/process
echo ================================

echo Docker Compose restart and test URL generation completed!
echo ================================
pause
