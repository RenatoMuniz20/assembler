// Maior.asm - programa de teste COM símbolos (escrito pela dupla)
// Calcula RAM[2] = maior(RAM[0], RAM[1]).
// Exercita: rótulos usados antes de declarados e símbolos pré-definidos.

   @R0
   D=M              // D = primeiro número
   @R1
   D=D-M            // D = primeiro - segundo
   @PRIMEIRO
   D;JGT            // se o primeiro é maior, vai para PRIMEIRO
   @R1
   D=M              // senão, D = segundo número
   @GRAVA
   0;JMP
(PRIMEIRO)
   @R0
   D=M              // D = primeiro número
(GRAVA)
   @R2
   M=D              // RAM[2] = maior
(FIM)
   @FIM
   0;JMP            // laço infinito
