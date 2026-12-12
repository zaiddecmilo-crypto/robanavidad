@echo off
setlocal EnableExtensions
cd /d "%~dp0"
title Compilar Robanavidad.exe - Forge 1.20.1

echo ==============================================
echo       ROBANAVIDAD.EXE - COMPILADOR
 echo       Minecraft Java 1.20.1 / Forge
 echo ==============================================
echo.

where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: No se encontro Java.
  echo Instala Java JDK 17 y vuelve a ejecutar este archivo.
  pause
  exit /b 1
)

echo Java detectado:
java -version 2>&1
echo.

set "GRADLE_HOME=%LOCALAPPDATA%\XMCStudio\Gradle\gradle-8.8"
if not exist "%GRADLE_HOME%\bin\gradle.bat" (
  echo Gradle 8.8 no esta instalado. Se descargara automaticamente.
  echo Se necesita conexion a Internet la primera vez.
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $root=Join-Path $env:LOCALAPPDATA 'XMCStudio\Gradle'; New-Item -ItemType Directory -Force -Path $root; $zip=Join-Path $env:TEMP 'gradle-8.8-bin.zip'; Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-8.8-bin.zip' -OutFile $zip; Expand-Archive -LiteralPath $zip -DestinationPath $root -Force; Remove-Item $zip -Force"
  if errorlevel 1 (
    echo.
    echo ERROR: No se pudo descargar Gradle. Comprueba tu conexion e intenta otra vez.
    pause
    exit /b 1
  )
)

echo.
echo Compilando el mod... La primera compilacion puede tardar porque descargara Forge y GeckoLib.
echo.
call "%GRADLE_HOME%\bin\gradle.bat" --no-daemon clean build
if errorlevel 1 (
  echo.
  echo ERROR: La compilacion fallo. Copia el mensaje de error para poder corregirlo.
  pause
  exit /b 1
)

if not exist "build\libs\robanavidad_exe-1.0.0.jar" (
  echo.
  echo ERROR: Gradle termino, pero no se encontro el JAR esperado en build\libs.
  pause
  exit /b 1
)

echo.
echo ==============================================
echo COMPILACION COMPLETADA
echo ==============================================
echo JAR creado:
echo %CD%\build\libs\robanavidad_exe-1.0.0.jar
echo.
echo Para instalarlo, lee INSTALACION.txt.
echo.
pause
exit /b 0
