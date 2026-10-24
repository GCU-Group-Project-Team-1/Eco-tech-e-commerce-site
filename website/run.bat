@echo off
setlocal
cd /d "%~dp0"
if not exist build mkdir build
set JDBC=java-reference\mariadb-java-client-3.5.10.jar
javac -encoding UTF-8 -cp "%JDBC%" -d build EcoTechServer.java java-reference\DBManager.java java-reference\Phone.java java-reference\Listing.java java-reference\SustainabilityScore.java java-reference\Main.java
if errorlevel 1 (
  echo Java compilation failed. Check the messages above.
  pause
  exit /b 1
)
java -cp "build;%JDBC%" EcoTechServer
pause
