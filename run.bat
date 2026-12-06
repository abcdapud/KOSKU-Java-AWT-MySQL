
@echo off
title KOSKU - Sistem Manajemen Kos
setlocal

cd /d "%~dp0"

echo ==========================================
echo       KOSKU - SISTEM MANAJEMEN KOS
echo ==========================================
echo.

if not exist "config\db.properties" (
    echo [ERROR] File konfigurasi database tidak ditemukan.
    echo Periksa folder config.
    pause
    exit /b 1
)

if not exist "lib\mysql-connector-j-8.4.0.jar" (
    echo [ERROR] MySQL Connector tidak ditemukan.
    pause
    exit /b 1
)

echo [1/3] Membersihkan hasil kompilasi...
if exist out rmdir /s /q out
mkdir out

echo [2/3] Mengompilasi program Java...

javac -encoding UTF-8 -sourcepath "src\main\java" -cp "lib\mysql-connector-j-8.4.0.jar" -d out "src\main\java\id\kosku\Main.java"

if errorlevel 1 (
    echo.
    echo [ERROR] Kompilasi gagal.
    pause
    exit /b 1
)

echo.
echo [3/3] Menjalankan aplikasi KOSKU...
echo.

java -cp "out;lib\mysql-connector-j-8.4.0.jar" id.kosku.Main

echo.
echo Aplikasi KOSKU telah ditutup.
pause
