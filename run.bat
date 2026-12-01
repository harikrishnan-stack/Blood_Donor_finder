@echo off
setlocal
if not exist out mkdir out
dir /s /B src\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 (
    del sources.txt
    echo Compilation failed.
    exit /b 1
)
del sources.txt
echo Main-Class: com.blooddonorfinder.Main> MANIFEST.MF
jar cfm BloodDonorFinder.jar MANIFEST.MF -C out .
java -jar BloodDonorFinder.jar
