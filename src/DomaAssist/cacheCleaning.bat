@echo off
setlocal EnableExtensions
title Limpeza de cache - DomaAssist
cd /d "%~dp0" || goto :invalid
if not exist "gradlew.bat" goto :invalid
if not exist "app\src\main\AndroidManifest.xml" goto :invalid
echo Projeto: "%CD%"
echo.
echo Feche o Android Studio e pause o OneDrive antes de continuar.
echo Serao removidas somente: .gradle, build e app\build.
choice /c SN /n /m "Continuar? [S/N] "
if errorlevel 2 exit /b 0
if not errorlevel 1 exit /b 1
call gradlew.bat --stop
if errorlevel 1 (
    echo Falha ao encerrar o Gradle. Limpeza cancelada.
    pause
    exit /b 1
)
set "FAILED=0"
for %%D in (".gradle" "build" "app\build") do call :remove "%%~D"
echo.
if "%FAILED%"=="1" (
    echo Limpeza incompleta. Verifique processos e arquivos bloqueados.
    pause
    exit /b 1
)
echo Limpeza concluida com sucesso.
echo Abra o Android Studio e compile novamente.
pause
exit /b 0

:remove
if not exist "%~1\" (
    echo [IGNORADO] %~1 - pasta inexistente.
    exit /b 0
)
echo Removendo %~1 ...
rd /s /q "%~1"
if exist "%~1\" (
    echo [ERRO] %~1 nao foi removida completamente.
    set "FAILED=1"
) else (
    echo [OK] %~1
)
exit /b 0

:invalid
echo Coloque este BAT na raiz do projeto Android, ao lado de gradlew.bat.
pause
exit /b 1
