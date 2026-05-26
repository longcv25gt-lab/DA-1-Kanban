@echo off
setlocal
set "MVN_BIN=%~dp0.maven\apache-maven-3.9.6\bin\mvn.cmd"
if not exist "%MVN_BIN%" (
    echo [ERROR] Portable Maven not found. Please run powershell -ExecutionPolicy Bypass -File "%~dp0setup.ps1" first.
    exit /b 1
)
call "%MVN_BIN%" %*
endlocal
