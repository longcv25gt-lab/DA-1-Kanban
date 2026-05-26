# PowerShell script to download and configure portable Maven in the workspace

$ErrorActionPreference = "Stop"

$mavenVersion = "3.9.6"
$mavenZip = "apache-maven-$mavenVersion-bin.zip"
$mavenUrl = "https://archive.apache.org/dist/maven/maven-3/$mavenVersion/binaries/$mavenZip"
$mavenDirName = "apache-maven-$mavenVersion"
$localMavenPath = Join-Path $PSScriptRoot ".maven"

Write-Host "==================================================" -ForegroundColor Cyan
Write-Host "   Smart Kanban Planner - Thiết lập môi trường    " -ForegroundColor Cyan
Write-Host "==================================================" -ForegroundColor Cyan

# Check if Java is installed
$javaCheck = Get-Command java -ErrorAction SilentlyContinue
if ($javaCheck) {
    Write-Host "Tìm thấy Java tại: $($javaCheck.Source)" -ForegroundColor Green
} else {
    Write-Host "LỖI: Không tìm thấy Java trên máy của bạn. Vui lòng cài đặt Java JDK trước khi chạy." -ForegroundColor Red
    exit 1
}

# Download Maven if not already downloaded
if (-not (Test-Path $localMavenPath)) {
    Write-Host "Đang chuẩn bị tải Maven $mavenVersion di động..." -ForegroundColor Yellow
    New-Item -ItemType Directory -Path $localMavenPath -Force | Out-Null
    
    $zipPath = Join-Path $localMavenPath $mavenZip
    
    Write-Host "Đang tải xuống từ: $mavenUrl" -ForegroundColor Yellow
    try {
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
        Invoke-WebRequest -Uri $mavenUrl -OutFile $zipPath -UserAgent "Mozilla/5.0"
        Write-Host "Đã tải xong Maven zip." -ForegroundColor Green
    } catch {
        Write-Host "Lỗi khi tải Maven: $_" -ForegroundColor Red
        Write-Host "Vui lòng kiểm tra kết nối internet của bạn." -ForegroundColor Red
        exit 1
    }
    
    Write-Host "Đang giải nén Maven..." -ForegroundColor Yellow
    try {
        Expand-Archive -Path $zipPath -DestinationPath $localMavenPath -Force
        Remove-Item -Path $zipPath -Force
        Write-Host "Giải nén thành công!" -ForegroundColor Green
    } catch {
        Write-Host "Lỗi khi giải nén Maven: $_" -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "Maven di động đã được cài đặt sẵn tại $localMavenPath" -ForegroundColor Green
}

# Create mvnw.cmd (Maven Wrapper) locally in root for ease of use
$mvnBinPath = Join-Path $localMavenPath $mavenDirName
$mvnBinPath = Join-Path $mvnBinPath "bin"
$mvnBinPath = Join-Path $mvnBinPath "mvn.cmd"
if (Test-Path $mvnBinPath) {
    # Generate mvnw.cmd in root
    $cmdContent = @"
@echo off
setlocal
set "MVN_BIN=%~dp0.maven\$mavenDirName\bin\mvn.cmd"
if not exist "%MVN_BIN%" (
    echo [ERROR] Portable Maven not found. Please run powershell -ExecutionPolicy Bypass -File "%~dp0setup.ps1" first.
    exit /b 1
)
call "%MVN_BIN%" %*
endlocal
"@
    $cmdContent | Out-File -FilePath (Join-Path $PSScriptRoot "mvnw.cmd") -Encoding ascii -Force
    Write-Host "Đã tạo tập lệnh chạy nhanh 'mvnw.cmd' thành công!" -ForegroundColor Green
} else {
    Write-Host "LỖI: Không tìm thấy tệp mvn.cmd tại $mvnBinPath!" -ForegroundColor Red
    exit 1
}

Write-Host "--------------------------------------------------" -ForegroundColor Cyan
Write-Host "Thiết lập hoàn tất! Bạn có thể sử dụng './mvnw.cmd' để chạy các lệnh Maven." -ForegroundColor Green
Write-Host "==================================================" -ForegroundColor Cyan
