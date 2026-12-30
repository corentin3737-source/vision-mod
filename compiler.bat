@echo off
cd /d "%~dp0"
call gradlew.bat build
if errorlevel 1 (echo ECHEC : copie le message d'erreur ci-dessus.) else (echo OK : le mod est dans build\libs)
pause
