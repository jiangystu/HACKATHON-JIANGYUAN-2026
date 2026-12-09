@echo off
setlocal
pushd "%~dp0" || exit /b 1

javac -encoding UTF-8 -d build -sourcepath . Main.java
if errorlevel 1 goto failed

java -cp build Main
if errorlevel 1 goto failed
popd
exit /b 0

:failed
echo.
echo Could not start Java Quiz Coach. Check the error above.
pause
popd
exit /b 1
