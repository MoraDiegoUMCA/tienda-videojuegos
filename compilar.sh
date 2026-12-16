#!/bin/sh
mkdir -p out
find src -name "*.java" > fuentes.txt
javac -encoding UTF-8 -cp "lib/*" -d out @fuentes.txt && rm fuentes.txt
