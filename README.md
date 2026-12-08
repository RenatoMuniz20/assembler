# Assembler — Montador Hack

Montador (*assembler*) que traduz programas em **Assembly Hack** (`.asm`) para **código de máquina binário** (`.hack`), executável no CPU Emulator do Nand2Tetris.

Projeto da disciplina de Compiladores (capítulo 6 de *The Elements of Computing Systems*).

---

## 🎥 Vídeo de Apresentação e Demonstração

**▶️ [Assista à demonstração completa no YouTube](https://youtu.be/lg-D3EdtlzI?is=ymc-LBu-AD3nzEGc)**

---

## ☕ Linguagem

- **Java 17 ou superior** (desenvolvido com o JDK *(completar com a saída de `java -version`)*)
- Build: **Maven** (opcional) ou apenas o JDK, com os scripts `build.bat` / `build.sh`
- Testes: **JUnit 5**

**Por que Java?** É a linguagem que a dupla mais domina. Os tipos estáticos ajudam a evitar erros de tradução. `enum` e `Map` deixam as tabelas do montador explícitas. A própria suíte do Nand2Tetris é escrita em Java.

## 🗂️ Estrutura

```
assembler/
├── assembler.bat / assembler      # executa o montador (Windows / Linux, macOS, Git Bash)
├── build.bat / build.sh           # compila só com o JDK
├── pom.xml                        # build Maven + JUnit 5
├── src/main/java/assembler/
│   ├── parser/                    # Parser, InstructionType
│   ├── code/                      # Code: tabelas comp, dest e jump
│   ├── symboltable/               # SymbolTable: rótulos, variáveis, pré-definidos
│   └── main/                      # Main (linha de comando), HackAssembler (duas passagens)
├── src/test/java/assembler/       # testes unitários e de integração (JUnit 5)
├── src/test/resources/programas/  # programas de teste escritos pela dupla + .hack esperados
└── tests/                         # programas do Project 06 + .hack de referência
```

> O enunciado sugere a pasta `symbol_table/`. Em Java, a convenção é escrever nomes de pacote só com letras minúsculas e sem `_`. Por isso o pacote se chama `symboltable`.

### Fluxo de dados

```
Prog.asm ──► Parser ──► tipo + campos ──┬──► Code ─────────► bits da C-instruction
                                        └──► SymbolTable ──► endereço da A-instruction
                                                  │
                                  HackAssembler (2 passagens) ──► Main ──► Prog.hack
```

| Classe | Responsabilidade |
| --- | --- |
| `Parser` | Lê o arquivo, remove comentários e espaços, e entrega uma instrução por vez (`instructionType`, `symbol`, `dest`, `comp`, `jump`) |
| `Code` | Traduz os mnemônicos em bits (tabelas imutáveis com `Map.ofEntries`) |
| `SymbolTable` | `addEntry`, `contains` e `getAddress`, já com `R0`–`R15`, `SP`, `LCL`, `ARG`, `THIS`, `THAT`, `SCREEN` e `KBD` |
| `HackAssembler` | **1ª passagem**: registra os rótulos. **2ª passagem**: gera o código e aloca as variáveis a partir de 16 |
| `Main` | Recebe o caminho do `.asm`, grava o `.hack` e mostra os erros com o número da linha |

## 🔨 Build

**Opção 1: só com o JDK (Windows)**

```bat
build.bat
```

**Opção 2: com Maven**

```bat
mvn package
```

As duas opções compilam em `target\classes`. O Maven também gera `target\assembler.jar` e roda os testes.

## ▶️ Execução

```bat
assembler tests\max\Max.asm        :: Windows (cmd ou PowerShell: .\assembler ...)
./assembler tests/max/Max.asm      # Git Bash, Linux ou macOS
java -jar target\assembler.jar tests\max\Max.asm   # depois de "mvn package"
```

O `.hack` é gerado na mesma pasta do `.asm`, com o mesmo nome. Se a compilação ainda não existir, o script `assembler` chama o build automaticamente.

Exemplo de erro (com o número da linha):

```
> assembler Bad.asm
Erro em Bad.asm, linha 3: comp inválido: 'D+D' em 'D=D+D'
```

## 🧪 Testes

**Testes automatizados (JUnit 5)**: no VS Code, abra a aba *Testing* (ícone de frasco) e clique em *Run Tests*. Pelo terminal, use `mvn test`.

| Classe de teste | O que verifica |
| --- | --- |
| `CodeTest` | As 28 entradas de `comp`, as 10 de `dest` (inclusive `DM` e `ADM`), as 8 de `jump` e a A-instruction |
| `ParserTest` | Comentários, espaços, linhas vazias, `\r\n` do Windows, BOM, tipos e decomposição `dest=comp;jump` |
| `SymbolTableTest` | Símbolos pré-definidos, inclusão e consulta |
| `HackAssemblerTest` | Programas completos, rótulos usados antes da declaração, variáveis a partir de 16 e erros |

**Validação com os programas do Project 06**: o `.hack` de referência foi gerado com o Assembler oficial do Nand2Tetris e salvo como `*_referencia.hack`. A comparação:

```bash
# Git Bash
diff --strip-trailing-cr tests/max/Max.hack tests/max/Max_referencia.hack   # nenhuma saída = idênticos
```

```powershell
# PowerShell (compara linha a linha, na ordem): True = idênticos
((Get-Content tests\max\Max.hack) -join "`n") -eq ((Get-Content tests\max\Max_referencia.hack) -join "`n")
```

Para conferir todos os programas de uma vez, use o script `comparar.ps1`:

```powershell
powershell -ExecutionPolicy Bypass -File comparar.ps1
```

### Resultados

| Programa | Etapa | Instruções | `diff` com a referência | CPU Emulator |
| --- | --- | --- | --- | --- |
| `add/Add.asm` | 1 | *(n)* | ⬜ | ⬜ `RAM[0] = 5` |
| `max/MaxL.asm` | 1 | *(n)* | ⬜ | ⬜ |
| `rect/RectL.asm` | 1 | *(n)* | ⬜ | ⬜ |
| `pong/PongL.asm` | 1 | *(n)* | ⬜ | ⬜ |
| `max/Max.asm` | 2 | *(n)* | ⬜ | ⬜ |
| `rect/Rect.asm` | 2 | *(n)* | ⬜ | ⬜ |
| `pong/Pong.asm` | 2 | *(n)* | ⬜ | ⬜ |

*(Troque ⬜ por ✅ depois de conferir. O número de instruções aparece na saída do montador.)*

## 🧠 Decisões de implementação

- **Duas passagens**: a primeira só registra os rótulos (um rótulo pode ser usado antes de ser declarado, como em `@END` ... `(END)`). A segunda gera o código, e todo símbolo desconhecido nessa passagem é uma variável nova, alocada a partir do endereço 16.
- **`DM` e `ADM`** são aceitos como sinônimos de `MD` e `AMD`, como a especificação do livro permite. Eles aparecem em `Rect.asm` e `Pong.asm`.
- **Entrada robusta**: o montador aceita finais de linha do Windows (`\r\n`), tabulações, espaços dentro da instrução (`D = M + 1`) e o BOM que alguns editores colocam no início de arquivos UTF-8.
- **Saída sempre com `\n`**, e não com o separador do Windows, para o `.hack` ser idêntico ao de referência.
- **Erros com o número da linha**: mnemônico inválido, valor fora de 15 bits (0–32767), rótulo duplicado e símbolo que começa com dígito.
- **`HackAssembler` não acessa arquivos**: recebe linhas e devolve linhas. Assim a montagem inteira pode ser testada no JUnit.

## 🏷️ Versionamento

- Tag **`etapa1`**: montador sem símbolos (Add, MaxL, RectL e PongL corretos).
- Commits no padrão `tipo(escopo): descrição` (`feat`, `test`, `docs`, `build`, `chore`).

## 🎥 Vídeo de Apresentação

🔗 *(link do vídeo — YouTube não listado, Google Drive ou Vimeo)*

---


## 👥 Créditos

**Alunos:**

| Nome completo | Matrícula |
|---|---|
| José Nunes de Sousa Neto | 20250071231 |
| Renato Muniz Gomes | 20250071330 |

**Disciplina:** EECP0026 — Compiladores

**Professor:** Prof. Dr. Sergio Souza Costa

**Instituição:** UFMA — Universidade Federal do Maranhão

**Semestre:** 2026.2

---

<div align="center">

**Este repositório possui fins acadêmicos.**

</div>
