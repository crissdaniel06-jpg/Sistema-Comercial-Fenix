@echo off
cd /d "%~dp0\web"
echo Iniciando Portal Web Sistema Comercial Fenix (Sprint 3 - Supabase)...
echo Abre en tu navegador: http://localhost:5500
start "" http://localhost:5500
python -m http.server 5500
if errorlevel 1 pause
