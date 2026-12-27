@echo off
title Gagasin.Aja - Java Servlet dan JDBC Server
echo ============================================================
echo   GAGASIN.AJA - Build dan Run Web Application (Java + JDBC)
echo ============================================================

set "JAVAC=C:\Program Files\Java\jdk-27\bin\javac.exe"
set "JAVA=C:\Program Files\Java\jdk-27\bin\java.exe"

if not exist "%JAVAC%" (
    set "JAVAC=javac"
    set "JAVA=java"
)

if not exist "build\classes" mkdir "build\classes"

echo [1/2] Mengkompilasi seluruh kode Java backend...
dir /s /B backend\src\main\java\*.java > build\sources.txt
"%JAVAC%" -encoding UTF-8 -cp "backend\lib\*" -d "build\classes" @build\sources.txt
if errorlevel 1 (
    echo [ERROR] Kompilasi gagal! Periksa pesan error di atas.
    exit /b 1
)

echo [2/2] Menyalakan Apache Tomcat Embedded di http://localhost:8080/ ...
"%JAVA%" -cp "build\classes;backend\lib\*" com.gagasinaja.servlet.AppLauncher 8080
