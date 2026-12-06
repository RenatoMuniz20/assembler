package assembler.main;

import assembler.code.Code;
import assembler.parser.Parser;
import assembler.symboltable.SymbolTable;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Montador completo (Etapa 2): traduz um programa Assembly Hack, com
 * símbolos, para código de máquina, em duas passagens.
 *
 * <ol>
 *   <li><b>Primeira passagem</b>: só registra os rótulos {@code (XXX)} com o
 *       endereço da próxima instrução. Não gera código.</li>
 *   <li><b>Segunda passagem</b>: gera o código; símbolos desconhecidos em
 *       {@code @xxx} são variáveis novas, alocadas a partir do endereço 16.</li>
 * </ol>
 *
 * <p>Não lê nem grava arquivos: recebe as linhas do {@code .asm} e devolve as
 * linhas do {@code .hack}. Isso facilita os testes.
 */
public class HackAssembler {

    /** Primeiro endereço de RAM livre para variáveis (R0–R15 ocupam 0–15). */
    private static final int FIRST_VARIABLE_ADDRESS = 16;

    /** Símbolo Hack: letras, dígitos, '_', '.', '$' e ':', sem começar com dígito. */
    private static final Pattern SYMBOL = Pattern.compile("[A-Za-z_.$:][A-Za-z0-9_.$:]*");
    private static final Pattern NUMBER = Pattern.compile("[0-9]+");

    private final SymbolTable symbols = new SymbolTable();
    private int nextVariableAddress = FIRST_VARIABLE_ADDRESS;

    /** Traduz as linhas de um {@code .asm} para as linhas de um {@code .hack}. */
    public List<String> assemble(List<String> sourceLines) {
        firstPass(new Parser(sourceLines));
        return secondPass(new Parser(sourceLines));
    }

    /** Primeira passagem: registra cada rótulo com o endereço (ROM) da próxima instrução. */
    private void firstPass(Parser parser) {
        int romAddress = 0;
        while (parser.hasMoreInstructions()) {
            parser.advance();
            switch (parser.instructionType()) {
                case L_INSTRUCTION -> {
                    String label = symbolOf(parser);
                    if (symbols.contains(label)) {
                        throw new AssemblyException(parser.lineNumber(),
                                "rótulo declarado mais de uma vez (ou nome reservado): '" + label + "'");
                    }
                    symbols.addEntry(label, romAddress);
                }
                case A_INSTRUCTION, C_INSTRUCTION -> romAddress++;
            }
        }
    }

    /** Segunda passagem: gera uma linha binária para cada A- ou C-instruction. */
    private List<String> secondPass(Parser parser) {
        List<String> output = new ArrayList<>();
        while (parser.hasMoreInstructions()) {
            parser.advance();
            try {
                switch (parser.instructionType()) {
                    case A_INSTRUCTION -> output.add(Code.aInstruction(resolve(parser)));
                    case C_INSTRUCTION -> output.add(
                            Code.cInstruction(parser.dest(), parser.comp(), parser.jump()));
                    case L_INSTRUCTION -> { /* rótulo: nada a gerar */ }
                }
            } catch (IllegalArgumentException e) {
                throw new AssemblyException(parser.lineNumber(),
                        e.getMessage() + " em '" + parser.currentInstruction() + "'");
            }
        }
        return output;
    }

    /** Valor de {@code @xxx}: número, símbolo já conhecido, ou variável nova. */
    private int resolve(Parser parser) {
        String symbol = parser.symbol();
        if (NUMBER.matcher(symbol).matches()) {
            return parseNumber(symbol);
        }
        if (!SYMBOL.matcher(symbol).matches()) {
            throw new IllegalArgumentException("símbolo inválido: '" + symbol + "'");
        }
        if (!symbols.contains(symbol)) {
            symbols.addEntry(symbol, nextVariableAddress++);
        }
        return symbols.getAddress(symbol);
    }

    private static int parseNumber(String digits) {
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            // número com dígitos demais para um int; o Code rejeita da mesma forma
            throw new IllegalArgumentException("valor fora do intervalo de 15 bits (0 a "
                    + Code.MAX_ADDRESS + "): " + digits);
        }
    }

    private static String symbolOf(Parser parser) {
        try {
            String symbol = parser.symbol();
            if (!SYMBOL.matcher(symbol).matches()) {
                throw new IllegalArgumentException("nome de rótulo inválido: '" + symbol + "'");
            }
            return symbol;
        } catch (IllegalArgumentException e) {
            throw new AssemblyException(parser.lineNumber(), e.getMessage());
        }
    }
}
