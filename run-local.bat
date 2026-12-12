@echo off
REM GoRent - run the whole site on your own computer. No database, email account or secrets needed.
REM Needs Java 25 (JDK). Verification codes are printed in this window.
cd /d "%~dp0gorent"
for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\jdk-25*" "%~dp0jdk-25*" "%~dp0jdk25*") do if exist "%%~D\bin\java.exe" set "JAVA_HOME=%%~D"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
where java >nul 2>nul || goto nojava
REM Use the first free port starting at 8080 (Steam and other programs sometimes use 8080)
set PORT=8080
:findport
netstat -ano | findstr /R /C:":%PORT% .*LISTENING" >nul && (set /a PORT+=1 & goto findport)
echo Starting GoRent on http://localhost:%PORT% ... the browser opens by itself in about 30 seconds.
echo Demo login: username ahmed_riyadh  password Demo@1234
echo Email codes (sign up / login) appear in this window. Press Ctrl+C to stop.
start "" cmd /c "timeout /t 30 >nul & start http://localhost:%PORT%"
call mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mock,standalone" "-Dspring-boot.run.arguments=--server.port=%PORT%"
pause
exit /b 0
:nojava
echo Java 25 not found. Install the Temurin 25 JDK from https://adoptium.net and run this file again.
pause
exit /b 1
