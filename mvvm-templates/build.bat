@echo off
setlocal
set "JAVA_HOME=E:\Program Files\JetBrains\Android Studio Quail3\jbr"
if not exist "%JAVA_HOME%\bin\java.exe" (
  echo JAVA_HOME not found: %JAVA_HOME%
  echo Edit build.bat / root gradle.properties androidStudioPath to match your Android Studio install.
  exit /b 1
)
if exist "D:\Android\.gradle" set "GRADLE_USER_HOME=D:\Android\.gradle"
pushd "%~dp0.."
call gradlew.bat :mvvm-templates:buildPlugin %*
popd
echo.
echo Plugin zip:
dir /b "%~dp0build\distributions\*.zip" 2>nul
endlocal
