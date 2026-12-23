@echo off
rem Starts HelpDesk on http://localhost:8096
if not defined JAVA_HOME if exist "%USERPROFILE%\.jdks\ms-21.0.11" set "JAVA_HOME=%USERPROFILE%\.jdks\ms-21.0.11"
cd /d "%~dp0.."
call .\mvnw.cmd -q -B spring-boot:run
