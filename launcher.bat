@echo off
REM ============================================================
REM  Launcher grafico (popup): escolha Java puro (JDK) ou Spring.
REM  Duplo-clique neste arquivo para abrir a janela de escolha.
REM ============================================================
setlocal
cd /d "%~dp0"

REM Caminho da raiz SEM a barra final (para o argumento sair limpo,
REM sem a barra "escapando" a aspa na hora de passar pro Java).
set "ROOT=%~dp0"
set "ROOT=%ROOT:~0,-1%"

REM Compila o modulo puro (onde mora a classe Launcher, que so usa Swing do JDK).
call mvn -q -f cliente-core-java\pom.xml compile
if errorlevel 1 goto :erro

REM Roda o Launcher diretamente (evita depender de -Dexec.mainClass).
java -cp "cliente-core-java\target\classes" com.dio.cliente.Launcher "%ROOT%"
if errorlevel 1 goto :erro
exit /b 0

:erro
echo.
echo [ERRO] Nao foi possivel iniciar o launcher.
echo Verifique se o Maven e o JDK estao no PATH (rode "mvn -v" e "java -version").
echo.
pause
exit /b 1
