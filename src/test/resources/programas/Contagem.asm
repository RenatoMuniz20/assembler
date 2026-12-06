// Contagem.asm - programa de teste COM símbolos (escrito pela dupla)
// Calcula RAM[1] = 1 + 2 + ... + RAM[0] e, se a soma for positiva,
// pinta os 16 primeiros pixels da tela; depois espera para sempre.
// Exercita: rótulos usados antes de declarados, variáveis (i, soma),
// símbolos pré-definidos (R0, R1, R2, SCREEN, KBD), DM e ADM,
// tabulação, espaços dentro da instrução e comentários no fim da linha.

    @R2
    ADM=0           // zera A, D e RAM[2]  (ADM é sinônimo de AMD)
    @i
    M=1             // i = 1
    @soma
    M=0             // soma = 0

(LOOP)
    @i
    D=M
    @R0
    D=D-M           // D = i - n
    @FIM_LOOP
    D;JGT           // se i > n, sai do laço
    @i
    D=M
    @soma
    M=D+M           // soma = soma + i
    @i
    DM = M+1        // i = i + 1  (DM é sinônimo de MD)
    @LOOP
    0 ; JMP
(FIM_LOOP)
    @soma
    D=M
    @R1
    M=D             // RAM[1] = soma
    @Espera.fim$1
    D;JLE           // soma <= 0: não pinta
    @SCREEN
	M=-1            // linha com tabulação, de propósito
(Espera.fim$1)
    @KBD
    D=M
    @Espera.fim$1
    0;JMP
