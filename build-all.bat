@echo off
setlocal
REM Build all plugin modules in this repo.
set "JAVA_HOME=E:\Program Files\Android Studio Rabbit3\jbr"
if not exist "%JAVA_HOME%\bin\java.exe" (
  echo JAVA_HOME not found: %JAVA_HOME%
  echo Edit build-all.bat / gradle.properties androidStudioPath to match your Android Studio install.
  exit /b 1
)
if exist "D:\Android\.gradle" set "GRADLE_USER_HOME=D:\Android\.gradle"
call "%~dp0gradlew.bat" :mvvm-templates:buildPlugin :otitan-templates:buildPlugin %*
echo.
echo Built plugin zips:
dir /s /b "%~dp0*\build\distributions\*.zip" 2>nul
endlocal
