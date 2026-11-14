@echo off
setlocal
echo ========================================================
echo   BOOLBET88 - Back-Office Database Management System
echo   Pemrograman Berorientasi Objek (Java Swing + MySQL)
echo ========================================================
echo.

if not exist "bin" mkdir "bin"

echo [1/2] Mengompilasi seluruh source code Java...
javac -encoding UTF-8 -cp "lib/*" -d bin src/boolbet88/util/*.java src/boolbet88/model/*.java src/boolbet88/view/*.java
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Kompilasi gagal! Periksa sintaks atau classpath Anda.
    pause
    exit /b %ERRORLEVEL%
)

echo [2/2] Menjalankan aplikasi BOOLBET88...
echo.
java -cp "bin;lib/*" boolbet88.view.LoginForm

endlocal
