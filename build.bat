@echo off
rem Compila o montador usando apenas o JDK (nao precisa de Maven).
rem Saida: target\classes (a mesma pasta usada pelo Maven e pelo VS Code).
setlocal
pushd "%~dp0"
if exist target\classes rmdir /s /q target\classes
javac --release 17 -encoding UTF-8 -d target\classes --source-path src\main\java src\main\java\assembler\main\Main.java
if errorlevel 1 (
    echo Falha na compilacao.
    popd
    exit /b 1
)
echo Compilado com sucesso em target\classes
popd
exit /b 0
