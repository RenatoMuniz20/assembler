@echo off
rem Uso: assembler caminho\Prog.asm   (gera caminho\Prog.hack)
setlocal
set "ROOT=%~dp0"
if not exist "%ROOT%target\classes\assembler\main\Main.class" (
    call "%ROOT%build.bat" || exit /b 1
)
java -cp "%ROOT%target\classes" assembler.main.Main %*
