@echo off
echo Dang dong goi VoidTitle-1.0.0.jar...
mvn clean package
if %errorlevel% neq 0 (
    echo Loi: Hay dam bao may da cai JDK 21 va Maven (mvn).
    pause
    exit /b %errorlevel%
)
echo Thanh cong! File JAR nam tai: target\VoidTitle-1.0.0.jar
pause
