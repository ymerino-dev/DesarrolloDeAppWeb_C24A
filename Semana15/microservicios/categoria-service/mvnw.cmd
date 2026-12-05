@echo off
setlocal
powershell.exe -NoLogo -NoProfile -ExecutionPolicy Bypass -File "%~dp0..\mvnw-bootstrap.ps1" %*
exit /b %ERRORLEVEL%
