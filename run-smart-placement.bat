@echo off
setlocal

set "JAVA_HOME=D:\jdk17\jdk-17.0.20.1+1"
set "PATH=%JAVA_HOME%\bin;D:\maven\apache-maven-3.9.16\bin;%PATH%"

cd /d "%~dp0"

mvn spring-boot:run

endlocal
