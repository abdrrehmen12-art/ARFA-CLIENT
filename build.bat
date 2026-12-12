@echo off
REM Needs JDK 8 as JAVA_HOME and Gradle 2.14.1 on PATH
call gradle setupDecompWorkspace
call gradle build
echo.
echo Done. Your jar is in build\libs\ArfaClient-1.0.jar
pause
