@echo off
setlocal
set VERSION=8.13
if "%GRADLE_USER_HOME%"=="" set GRADLE_USER_HOME=%USERPROFILE%\.gradle
set BASE=%GRADLE_USER_HOME%\wrapper\manual\gradle-%VERSION%
if not exist "%BASE%in\gradle.bat" (
  if not exist "%GRADLE_USER_HOME%\wrapper\manual" mkdir "%GRADLE_USER_HOME%\wrapper\manual"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$u='https://services.gradle.org/distributions/gradle-%VERSION%-bin.zip'; $z=Join-Path $env:TEMP 'gradle-%VERSION%-bin.zip'; Invoke-WebRequest $u -OutFile $z; Expand-Archive -Force $z '%GRADLE_USER_HOME%\wrapper\manual'"
  if errorlevel 1 exit /b 1
)
call "%BASE%in\gradle.bat" -p "%~dp0" %*
