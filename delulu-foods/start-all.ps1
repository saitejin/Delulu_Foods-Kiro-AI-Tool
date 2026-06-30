#!/usr/bin/env pwsh
# ============================================================
#   Delulu Foods — Start All Services
#   Run this script once to start the entire application.
#   Double-click or run:  .\start-all.ps1
# ============================================================

$ROOT  = Split-Path -Parent $MyInvocation.MyCommand.Path
$MVN   = "C:\Users\saina\maven\apache-maven-3.9.6\bin\mvn.cmd"
$env:PATH = "C:\Users\saina\maven\apache-maven-3.9.6\bin;$env:PATH"

# Ensure MySQL is running
Write-Host "Starting MySQL..." -ForegroundColor Yellow
Start-Service -Name "MySQL80" -ErrorAction SilentlyContinue
Start-Sleep -Seconds 3

function Start-Service-Window($name, $dir) {
    Write-Host "Starting $name..." -ForegroundColor Cyan
    Start-Process "cmd.exe" -ArgumentList "/c title $name && cd /d `"$dir`" && `"$MVN`" spring-boot:run" -WindowStyle Normal
    Start-Sleep -Seconds 2
}

# 1. Service Registry first — everything depends on it
Start-Service-Window "1-ServiceRegistry" "$ROOT\service-registry"
Write-Host "Waiting 30s for Eureka to start..." -ForegroundColor Gray
Start-Sleep -Seconds 30

# 2. Start all other backend services
Start-Service-Window "2-ApiGateway"      "$ROOT\api-gateway"
Start-Service-Window "3-AuthService"     "$ROOT\auth-service"
Start-Service-Window "4-UserService"     "$ROOT\user-service"
Start-Service-Window "5-RestaurantSvc"   "$ROOT\restaurant-service"
Start-Service-Window "6-OrderService"    "$ROOT\order-service"
Start-Service-Window "7-PaymentService"  "$ROOT\payment-service"
Start-Service-Window "8-DeliverySvc"     "$ROOT\delivery-service"
Start-Service-Window "9-Notification"    "$ROOT\notification-service"

Write-Host "Waiting 50s for all services to start..." -ForegroundColor Gray
Start-Sleep -Seconds 50

# 3. Start frontend
Write-Host "Starting Frontend..." -ForegroundColor Cyan
Start-Process "cmd.exe" -ArgumentList "/c title 10-Frontend && cd /d `"$ROOT\frontend`" && npm run dev" -WindowStyle Normal
Start-Sleep -Seconds 8

# 4. Final status check
Write-Host ""
Write-Host "============================================" -ForegroundColor Green
Write-Host "  CHECKING SERVICE STATUS..." -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Green

$ports = @(
    @{n="Frontend        "; p=3000},
    @{n="API Gateway     "; p=8080},
    @{n="Eureka Registry "; p=8761},
    @{n="Auth Service    "; p=8081},
    @{n="User Service    "; p=8082},
    @{n="Restaurant Svc  "; p=8083},
    @{n="Order Service   "; p=8084},
    @{n="Payment Service "; p=8085},
    @{n="Delivery Service"; p=8086},
    @{n="Notification    "; p=8087}
)

foreach ($svc in $ports) {
    try {
        $null = Invoke-WebRequest "http://localhost:$($svc.p)" -UseBasicParsing -TimeoutSec 4 -ErrorAction Stop
        Write-Host "  [UP]   $($svc.n) :$($svc.p)" -ForegroundColor Green
    } catch {
        Write-Host "  [STARTING] $($svc.n) :$($svc.p)" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "============================================" -ForegroundColor Green
Write-Host "  APP IS RUNNING!" -ForegroundColor Green
Write-Host "  Open browser: http://localhost:3000" -ForegroundColor White
Write-Host "  Eureka Dashboard: http://localhost:8761" -ForegroundColor White
Write-Host "============================================" -ForegroundColor Green
Write-Host ""
Write-Host "Test Accounts:" -ForegroundColor Cyan
Write-Host "  Admin  : admin@delulufoods.com / Admin@1234"
Write-Host "  Chef   : chef@delulufoods.com  / Chef@1234"
Write-Host ""
Read-Host "Press Enter to exit this window (services keep running)"
