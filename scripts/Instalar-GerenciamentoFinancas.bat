@echo off
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0install-windows.ps1" %*
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Ocorreu um erro durante a instalacao.
    pause
    exit /b %ERRORLEVEL%
)
echo.
echo Instalacao concluida!
pause
