package assembler.main;

import assembler.code.Code;
import assembler.parser.Parser;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Montador da Etapa 1: traduz programas Assembly Hack <b>sem símbolos</b>
 * (toda A-instruction é um número, como {@code @21}) em uma única passagem.
 *
 * <p>Não lê nem grava arquivos: recebe as linhas do {@code .asm} e devolve as
 * linhas do {@code .hack}. Isso facilita os testes.
 */
public class HackAssembler {

    private static final Pattern NUMBER = Pattern.compile("[0-9]+");

    /** Traduz as linhas de um {@code .asm} para as linhas de um {@code .hack}. */
    public List<String> assemble(List<String> sourceLines) {
        Parser parser = new Parser(sourceLines);
        List<String> output = new ArrayList<>();
        while (parser.hasMoreInstructions()) {
            parser.advance();
            try {
                switch (parser.instructionType()) {
                    case A_INSTRUCTION -> output.add(Code.aInstruction(resolve(parser)));
                    case C_INSTRUCTION -> output.add(
                            Code.cInstruction(parser.dest(), parser.comp(), parser.jump()));
                    case L_INSTRUCTION -> throw new IllegalArgumentException(
                            "rótulos ainda não são suportados (Etapa 1)");
                }
            } catch (IllegalArgumentException e) {
                throw new AssemblyException(parser.lineNumber(),
                        e.getMessage() + " em '" + parser.currentInstruction() + "'");
            }
        }
        return output;
    }

    /** Na Etapa 1, {@code @xxx} precisa ser um número. */
    private static int resolve(Parser parser) {
        String value = parser.symbol();
        if (!NUMBER.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "símbolos ainda não são suportados (Etapa 1): '" + value + "'");
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("valor fora do intervalo de 15 bits (0 a "
                    + Code.MAX_ADDRESS + "): " + value);
        }
    }
}
