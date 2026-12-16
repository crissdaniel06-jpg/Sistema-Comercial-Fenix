@echo off
cd /d "%~dp0"
java -jar SistemaComercialFenix_Sprint3.jar
if errorlevel 1 pause
