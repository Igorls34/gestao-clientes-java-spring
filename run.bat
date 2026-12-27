@echo off
REM ============================================================
REM  Script UNICO para rodar os projetos do estudo.
REM
REM  Uso:
REM    run.bat core [sqlite|memoria]   -> CLI do Java puro
REM    run.bat spring                  -> API Spring
REM
REM  Rodar sem argumentos mostra esta ajuda.
REM ============================================================

if /i "%~1"=="core"    goto :core
if /i "%~1"=="spring"  goto :spring
goto :ajuda

:core
    set "PERSISTENCIA=%~2"
    if "%PERSISTENCIA%"=="" set "PERSISTENCIA=sqlite"
    chcp 65001 >nul
    pushd "%~dp0cliente-core-java"
    call mvn -q compile exec:java -Dexec.args=%PERSISTENCIA%
    set "EXIT=%ERRORLEVEL%"
    popd
    exit /b %EXIT%

:spring
    if not exist "%~dp0cliente-api-spring" (
        echo.
        echo O projeto Spring ainda nao foi criado.
        echo.
        exit /b 1
    )
    pushd "%~dp0cliente-api-spring"
    call mvn spring-boot:run
    set "EXIT=%ERRORLEVEL%"
    popd
    exit /b %EXIT%

:ajuda
    echo.
    echo Uso:
    echo   run.bat core [sqlite^|memoria]   ^(CLI do Java puro^)
    echo   run.bat spring                   ^(API Spring^)
    echo.
    exit /b 1
