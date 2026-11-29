@echo off
cd /d "%~dp0frontend"
echo Starting ShopSense at http://localhost:5500
py -m http.server 5500
pause
