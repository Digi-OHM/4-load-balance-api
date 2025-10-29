@echo off
REM =========================================
REM Docker Compose Restart and Test URL Script (2 instances)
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

REM Step 5: Show test URLs for both instances
echo ================================
echo Test URLs for your services:
echo ================================
set HOST_PORT1=8081
set HOST_PORT2=8082
echo http://%HOST_IP%:%HOST_PORT1%/api/process/1
echo http://%HOST_IP%:%HOST_PORT2%/api/process/2
echo http://load-balance-dev.local:8080/api/process/3
echo ================================

echo Docker Compose restart and test URL generation completed!
echo ================================
pause
