@echo off
REM ============================================================
REM  Encerra a API Spring (processo Java escutando na porta).
REM  Porta vem da variavel PORT (padrao 8080), a mesma que o app le.
REM  Duplo-clique para parar o servidor.
REM ============================================================
setlocal

set "PORTA=%PORT%"
if "%PORTA%"=="" set "PORTA=8080"
set "PID="

REM Procura o PID que esta escutando (LISTENING) na porta 8080.
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080" ^| findstr "LISTENING"') do set "PID=%%a"

if "%PID%"=="" (
    echo Nenhum processo encontrado na porta %PORTA%.
    echo A API Spring provavelmente ja esta parada.
    echo.
    pause
    exit /b 0
)

echo Encerrando o processo %PID% (porta %PORTA%)...
taskkill /F /T /PID %PID% >nul 2>&1
if errorlevel 1 (
    echo Nao foi possivel encerrar o processo %PID%.
    echo.
    pause
    exit /b 1
)

echo API Spring encerrada com sucesso.
echo.
pause
exit /b 0
