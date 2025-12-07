@echo off
chcp 65001 >nul
echo ========================================
echo    FASTFEET - LAUNCH ALL SERVICES
echo    Backend + Frontend (Port 3001)
echo ========================================
echo.

echo [1/11] Starting Eureka Server (8761)...
start "FastFeet - Eureka Server" cmd /k "cd /d %~dp0eureka-server && mvn spring-boot:run"
timeout /t 15 /nobreak >nul
echo OK Eureka Server started

echo [2/11] Starting Config Server (8888)...
start "FastFeet - Config Server" cmd /k "cd /d %~dp0config-server && mvn spring-boot:run"
timeout /t 5 /nobreak >nul
echo OK Config Server started

echo [3/11] Starting API Gateway (8080)...
start "FastFeet - API Gateway" cmd /k "cd /d %~dp0api-gateway && mvn spring-boot:run"
timeout /t 5 /nobreak >nul
echo OK API Gateway started

echo [4/11] Starting User Service (8081)...
start "FastFeet - User Service" cmd /k "cd /d %~dp0user-service && mvn spring-boot:run"
timeout /t 5 /nobreak >nul
echo OK User Service started

echo [5/11] Starting Restaurant Service (8083)...
start "FastFeet - Restaurant Service" cmd /k "cd /d %~dp0restaurant-service && mvn spring-boot:run"
timeout /t 5 /nobreak >nul
echo OK Restaurant Service started

echo [6/11] Starting Order Service (8082)...
start "FastFeet - Order Service" cmd /k "cd /d %~dp0order-service && mvn spring-boot:run"
timeout /t 5 /nobreak >nul
echo OK Order Service started

echo [7/11] Starting Delivery Service (8084)...
start "FastFeet - Delivery Service" cmd /k "cd /d %~dp0delivery-service && mvn spring-boot:run"
timeout /t 5 /nobreak >nul
echo OK Delivery Service started

echo [8/11] Starting Payment Service (8085)...
start "FastFeet - Payment Service" cmd /k "cd /d %~dp0payment-service && mvn spring-boot:run"
timeout /t 5 /nobreak >nul
echo OK Payment Service started

echo [9/11] Starting Notification Service (8086)...
start "FastFeet - Notification Service" cmd /k "cd /d %~dp0notification-service && mvn spring-boot:run"
timeout /t 5 /nobreak >nul
echo OK Notification Service started

echo [10/11] Starting Rating Service (8087)...
start "FastFeet - Rating Service" cmd /k "cd /d %~dp0rating-service && mvn spring-boot:run"
timeout /t 5 /nobreak >nul
echo OK Rating Service started

echo [11/11] Starting Frontend (3001)...
cd /d %~dp0frontend
if not exist "node_modules" (
    echo Installing frontend dependencies...
    call npm install
    timeout /t 3 /nobreak >nul
)
start "FastFeet - Frontend" cmd /k "cd /d %~dp0frontend && npm run dev"
cd /d %~dp0
echo OK Frontend started

echo.
echo Waiting for services to initialize...
timeout /t 8 /nobreak >nul

echo.
echo ========================================
echo    ALL SERVICES STARTED SUCCESSFULLY!
echo ========================================
echo.
echo Frontend Application:
echo    http://localhost:3001
echo.
echo Backend Services:
echo    Eureka Dashboard: http://localhost:8761
echo    API Gateway: http://localhost:8080
echo.
echo API Documentation (Swagger):
echo    User Service: http://localhost:8081/swagger-ui.html
echo    Restaurant: http://localhost:8083/swagger-ui.html
echo    Order: http://localhost:8082/swagger-ui.html
echo    Delivery: http://localhost:8084/swagger-ui.html
echo    Payment: http://localhost:8085/swagger-ui.html
echo    Notification: http://localhost:8086/swagger-ui.html
echo    Rating: http://localhost:8087/swagger-ui.html
echo.
echo Opening browser in 3 seconds...
timeout /t 3 /nobreak >nul
start http://localhost:3001
echo.
echo Wait ~30 seconds for all services to fully start
echo    Then refresh the browser if needed
echo.
echo Press any key to exit...
pause >nul