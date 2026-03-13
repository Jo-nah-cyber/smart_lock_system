@REM ----------------------------------------------------------------------------
@REM Maven Wrapper startup batch script, Windows
@REM ----------------------------------------------------------------------------
@echo off
setlocal

set WRAPPER_DIR=%~dp0.mvn\wrapper
set WRAPPER_JAR=%WRAPPER_DIR%\maven-wrapper.jar
set WRAPPER_PROPERTIES=%WRAPPER_DIR%\maven-wrapper.properties

if not exist "%WRAPPER_JAR%" (
  echo Maven Wrapper jar not found: "%WRAPPER_JAR%"
  echo Please run: powershell -Command "Invoke-WebRequest -Uri https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar -OutFile .mvn\\wrapper\\maven-wrapper.jar"
  exit /b 1
)

if "%JAVA_HOME%"=="" (
  where java >nul 2>nul
  if errorlevel 1 (
    echo JAVA_HOME is not set and 'java' not found on PATH.
    exit /b 1
  )
  set JAVA_CMD=java
) else (
  set JAVA_CMD=%JAVA_HOME%\bin\java.exe
)

@REM IMPORTANT: avoid trailing backslash inside quotes (breaks Windows arg parsing)
set MAVEN_PROJECTBASEDIR=%~dp0.

if /I "%MVNW_VERBOSE%"=="1" (
  echo JAVA_CMD=%JAVA_CMD%
  echo WRAPPER_JAR=%WRAPPER_JAR%
  echo MAVEN_PROJECTBASEDIR=%MAVEN_PROJECTBASEDIR%
  echo ARGS=%*
  echo.
)

"%JAVA_CMD%" -Dmaven.multiModuleProjectDirectory="%MAVEN_PROJECTBASEDIR%" -classpath "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*

endlocal

