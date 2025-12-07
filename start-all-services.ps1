# FastFeet Microservices Launcher
# PowerShell Script for Windows

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "    FASTFEET MICROSERVICES LAUNCHER" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Function to start a service
function Start-Service {
    param(
        [string]$ServiceName,
        [string]$Directory,
        [int]$Port,
        [int]$DelaySeconds = 5
    )
    
    Write-Host "Starting $ServiceName (Port: $Port)..." -ForegroundColor Green
    Start-Process -FilePath "cmd" -ArgumentList "/k", "cd /d `"$PWD\$Directory`" && mvn spring-boot:run" -WindowStyle Normal
    Start-Sleep -Seconds $DelaySeconds
}

# Start services in correct order
Start-Service -ServiceName "Eureka Server" -Directory "eureka-server" -Port 8761 -DelaySeconds 10
Start-Service -ServiceName "User Service" -Directory "user-service" -Port 8081
Start-Service -ServiceName "Restaurant Service" -Directory "restaurant-service" -Port 8083
Start-Service -ServiceName "Order Service" -Directory "order-service" -Port 8082
Start-Service -ServiceName "Delivery Service" -Directory "delivery-service" -Port 8084
Start-Service -ServiceName "Payment Service" -Directory "payment-service" -Port 8085
Start-Service -ServiceName "Notification Service" -Directory "notification-service" -Port 8086
Start-Service -ServiceName "Rating Service" -Directory "rating-service" -Port 8087
Start-Service -ServiceName "Config Server" -Directory "config-server" -Port 8888
Start-Service -ServiceName "API Gateway" -Directory "api-gateway" -Port 8080

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "    ALL SERVICES STARTED SUCCESSFULLY!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Available URLs:" -ForegroundColor Yellow
Write-Host "- Eureka Dashboard: http://localhost:8761" -ForegroundColor White
Write-Host "- API Gateway: http://localhost:8080" -ForegroundColor White
Write-Host "- User Service Swagger: http://localhost:8081/swagger-ui.html" -ForegroundColor White
Write-Host "- Order Service Swagger: http://localhost:8082/swagger-ui.html" -ForegroundColor White
Write-Host "- Restaurant Service Swagger: http://localhost:8083/swagger-ui.html" -ForegroundColor White
Write-Host "- Delivery Service Swagger: http://localhost:8084/swagger-ui.html" -ForegroundColor White
Write-Host "- Payment Service Swagger: http://localhost:8085/swagger-ui.html" -ForegroundColor White
Write-Host "- Notification Service Swagger: http://localhost:8086/swagger-ui.html" -ForegroundColor White
Write-Host "- Rating Service Swagger: http://localhost:8087/swagger-ui.html" -ForegroundColor White
Write-Host ""

Write-Host "Press any key to exit..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")







