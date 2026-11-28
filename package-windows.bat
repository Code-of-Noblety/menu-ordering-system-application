@echo off
rem 1) In NetBeans: right-click the project > Clean and Build  (creates target\MenuOrderingSystem-1.0.jar)
rem 2) Run this file on a Windows PC that has JDK 17 or newer installed.
if exist dist-input rmdir /s /q dist-input
mkdir dist-input
copy target\MenuOrderingSystem-1.0.jar dist-input\
jpackage --type app-image --name KioskPOS --input dist-input --main-jar MenuOrderingSystem-1.0.jar --main-class com.cafe.menuordering.Launcher --dest dist
echo.
echo Done. Your program is in dist\KioskPOS\KioskPOS.exe
pause
