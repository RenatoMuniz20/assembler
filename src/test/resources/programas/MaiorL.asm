// MaiorL.asm - versão SEM símbolos de Maior.asm (escrita pela dupla)
// Calcula RAM[2] = maior(RAM[0], RAM[1]).

   @0
   D=M              // D = primeiro número
   @1
   D=D-M            // D = primeiro - segundo
   @10
   D;JGT            // se o primeiro é maior, vai para a instrução 10
   @1
   D=M              // senão, D = segundo número
   @12
   0;JMP
   @0
   D=M              // (10) D = primeiro número
   @2
   M=D              // (12) RAM[2] = maior
   @14
   0;JMP            // (14) laço infinito
