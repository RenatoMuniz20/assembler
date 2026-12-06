// Soma.asm - programa de teste SEM símbolos (escrito pela dupla)
// Calcula RAM[2] = RAM[0] + RAM[1].

@0
D=M      // D = RAM[0]
@1
D=D+M    // D = RAM[0] + RAM[1]
@2
M=D      // RAM[2] = D
@6
0;JMP    // laço infinito (fim)
