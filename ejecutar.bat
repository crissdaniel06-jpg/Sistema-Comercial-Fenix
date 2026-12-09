@echo off
cd /d "%~dp0"
java -jar SistemaComercialFenix.jar
if errorlevel 1 pause
