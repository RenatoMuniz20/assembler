// ContagemL.asm - versão SEM símbolos de Contagem.asm (escrita pela dupla)
// Variáveis: i = RAM[16], soma = RAM[17].
// Rótulos: LOOP = 6, FIM_LOOP = 20, Espera.fim$1 = 28.

    @2
    ADM=0           // zera A, D e RAM[2]
    @16
    M=1             // i = 1
    @17
    M=0             // soma = 0
    @16             // (6) LOOP
    D=M
    @0
    D=D-M           // D = i - n
    @20
    D;JGT           // se i > n, sai do laço
    @16
    D=M
    @17
    M=D+M           // soma = soma + i
    @16
    DM=M+1          // i = i + 1
    @6
    0;JMP
    @17             // (20) FIM_LOOP
    D=M
    @1
    M=D             // RAM[1] = soma
    @28
    D;JLE           // soma <= 0: não pinta
    @16384
    M=-1            // pinta 16 pixels
    @24576          // (28) espera
    D=M
    @28
    0;JMP
