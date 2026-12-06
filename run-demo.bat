@echo off
rem Mode demo: data contoh di memori, TANPA MySQL. Data hilang saat aplikasi ditutup.
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\main\java\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (echo Kompilasi gagal. Periksa pesan error di atas.&pause&exit /b 1)
java -cp out id.kosku.Main --demo
pause
