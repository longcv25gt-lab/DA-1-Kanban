# PowerShell script to run the Smart Kanban Planner application

$ErrorActionPreference = "Stop"

Write-Host "==================================================" -ForegroundColor Cyan
Write-Host "         Smart Kanban Planner - Đang chạy...      " -ForegroundColor Cyan
Write-Host "==================================================" -ForegroundColor Cyan

$mvnw = Join-Path $PSScriptRoot "mvnw.cmd"

if (-not (Test-Path $mvnw)) {
    Write-Host "Chưa chạy thiết lập! Đang chạy setup.ps1..." -ForegroundColor Yellow
    & (Join-Path $PSScriptRoot "setup.ps1")
}

Write-Host "Đang biên dịch và khởi động ứng dụng..." -ForegroundColor Yellow
& $mvnw clean compile exec:java

Write-Host "==================================================" -ForegroundColor Cyan
