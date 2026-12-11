@echo off
REM Compila y ejecuta el programa y las pruebas (Windows).
chcp 65001 >nul
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 -d out @fuentes.txt
del fuentes.txt
echo ^>^>^> Programa principal
java -Dfile.encoding=UTF-8 -cp out editormapas.aplicacion.Principal
echo.
echo ^>^>^> Pruebas
java -Dfile.encoding=UTF-8 -cp out pruebas.PruebasFlyweight
