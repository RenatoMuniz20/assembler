package assembler.main;

import assembler.parser.Parser;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

/**
 * Ponto de entrada do montador.
 *
 * <pre>
 *   assembler caminho/Prog.asm     → gera caminho/Prog.hack
 * </pre>
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Uso: assembler caminho/Prog.asm");
            System.exit(2);
        }
        Path input = Path.of(args[0]);
        if (!input.getFileName().toString().toLowerCase().endsWith(".asm")) {
            System.err.println("Erro: o arquivo de entrada deve ter a extensão .asm: " + input);
            System.exit(2);
        }
        Path output = outputPathFor(input);

        try {
            List<String> source = Parser.readLines(input);
            List<String> binary = new HackAssembler().assemble(source);
            writeHack(output, binary);
            System.out.println(input + " -> " + output + " (" + binary.size() + " instruções)");
        } catch (NoSuchFileException e) {
            System.err.println("Erro: arquivo não encontrado: " + input);
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Erro de leitura/escrita: " + e.getMessage());
            System.exit(1);
        } catch (AssemblyException e) {
            System.err.println("Erro em " + input + ", " + e.getMessage());
            System.exit(1);
        }
    }

    /** {@code dir/Prog.asm} → {@code dir/Prog.hack}. */
    static Path outputPathFor(Path input) {
        String name = input.getFileName().toString();
        String hackName = name.substring(0, name.length() - ".asm".length()) + ".hack";
        return input.resolveSibling(hackName);
    }

    /**
     * Grava uma instrução por linha. Usa sempre {@code \n} (e não o separador
     * do Windows) para o arquivo ser idêntico ao de referência.
     */
    private static void writeHack(Path output, List<String> lines) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(output, StandardCharsets.US_ASCII)) {
            for (String line : lines) {
                out.write(line);
                out.write('\n');
            }
        }
    }
}
