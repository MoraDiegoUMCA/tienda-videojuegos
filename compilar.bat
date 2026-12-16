@echo off
if not exist out mkdir out
powershell -NoProfile -Command "Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { Resolve-Path -Relative $_.FullName } | Set-Content -Encoding ascii fuentes.txt"
javac -encoding UTF-8 -cp "lib/*" -d out @fuentes.txt
set RESULTADO=%errorlevel%
del fuentes.txt
if %RESULTADO% neq 0 (
  echo.
  echo ERROR al compilar. Copie el mensaje de arriba.
) else (
  echo.
  echo Compilacion correcta
)
pause
