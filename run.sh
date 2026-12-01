#!/usr/bin/env bash
set -e
mkdir -p out
find src -name "*.java" > sources.txt
javac -d out @sources.txt
rm -f sources.txt
printf "Main-Class: com.blooddonorfinder.Main\n" > MANIFEST.MF
jar cfm BloodDonorFinder.jar MANIFEST.MF -C out .
java -jar BloodDonorFinder.jar
