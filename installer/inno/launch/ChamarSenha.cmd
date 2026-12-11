@echo off
setlocal EnableExtensions

set "APP_DIR=%~dp0"
set "JAVA=%ProgramFiles%\Onmex\runtime\bin\javaw.exe"

if not exist "%JAVA%" (
  set "JAVA=%ProgramFiles(x86)%\Onmex\runtime\bin\javaw.exe"
)

if not exist "%JAVA%" (
  set "JAVA=javaw.exe"
)

cd /d "%APP_DIR%"
start "" "%JAVA%" -jar "%APP_DIR%ChamarSenha.jar"