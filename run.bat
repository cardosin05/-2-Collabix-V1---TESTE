@echo off
chcp 65001 > nul
set "JAVAC_PATH=C:\ProgramData\UNIVALI\Portugol Studio\java\java-windows\bin\javac.exe"
set "JAVA_PATH=C:\ProgramData\UNIVALI\Portugol Studio\java\java-windows\bin\java.exe"

echo ===================================================
echo COMPILANDO COLLABIX V1...
echo ===================================================
if not exist bin mkdir bin

"%JAVAC_PATH%" -encoding UTF-8 -d bin -sourcepath src src/Main.java

if %ERRORLEVEL% neq 0 (
    echo [ERRO] Falha ao compilar o sistema Collabix.
    pause
    exit /b %ERRORLEVEL%
)

echo.
echo ===================================================
echo INICIANDO O SISTEMA COLLABIX V1...
echo ===================================================
echo.
"%JAVA_PATH%" -cp bin Main
echo.
echo Sistema finalizado.
pause
