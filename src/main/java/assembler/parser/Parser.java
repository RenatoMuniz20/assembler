package assembler.parser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Lê um programa Assembly Hack e entrega uma instrução por vez, já limpa
 * (sem comentários nem espaços) e decomposta em suas partes.
 *
 * <p>Uso típico:
 * <pre>
 *   Parser p = new Parser(Path.of("Prog.asm"));
 *   while (p.hasMoreInstructions()) {
 *       p.advance();
 *       switch (p.instructionType()) { ... }
 *   }
 * </pre>
 */
public class Parser {

    private final List<String> instructions = new ArrayList<>();
    /** Número da linha (1, 2, 3...) no arquivo original de cada instrução, para mensagens de erro. */
    private final List<Integer> lineNumbers = new ArrayList<>();
    private int index = -1;
    private String current;

    /** Abre o arquivo {@code .asm} e prepara a leitura. */
    public Parser(Path file) throws IOException {
        this(readLines(file));
    }

    /** Prepara a leitura a partir de linhas já carregadas (útil nos testes). */
    public Parser(List<String> sourceLines) {
        for (int i = 0; i < sourceLines.size(); i++) {
            String line = clean(sourceLines.get(i));
            if (!line.isEmpty()) {
                instructions.add(line);
                lineNumbers.add(i + 1);
            }
        }
    }

    /**
     * Lê todas as linhas do arquivo. Aceita finais de linha do Windows
     * ({@code \r\n}) e de Linux ({@code \n}) e ignora o BOM que alguns editores
     * do Windows colocam no início de arquivos UTF-8.
     */
    public static List<String> readLines(Path file) throws IOException {
        String content = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        if (content.startsWith("﻿")) {
            content = content.substring(1);
        }
        return content.lines().toList();
    }

    /** Remove o comentário ({@code //} até o fim da linha) e todos os espaços em branco. */
    static String clean(String line) {
        int comment = line.indexOf("//");
        if (comment >= 0) {
            line = line.substring(0, comment);
        }
        return line.replaceAll("\\s", "");
    }

    /** Indica se ainda há instruções a ler. */
    public boolean hasMoreInstructions() {
        return index + 1 < instructions.size();
    }

    /** Avança para a próxima instrução, que passa a ser a instrução atual. */
    public void advance() {
        if (!hasMoreInstructions()) {
            throw new IllegalStateException("não há mais instruções");
        }
        index++;
        current = instructions.get(index);
    }

    /** A instrução atual, já limpa (ex.: {@code "MD=M+1"}). */
    public String currentInstruction() {
        return current;
    }

    /** Linha do arquivo original em que está a instrução atual. */
    public int lineNumber() {
        return lineNumbers.get(index);
    }

    /** Tipo da instrução atual. */
    public InstructionType instructionType() {
        if (current.startsWith("@")) {
            return InstructionType.A_INSTRUCTION;
        }
        if (current.startsWith("(")) {
            return InstructionType.L_INSTRUCTION;
        }
        return InstructionType.C_INSTRUCTION;
    }

    /** Para {@code @xxx} ou {@code (xxx)}, devolve {@code xxx}. */
    public String symbol() {
        String symbol;
        switch (instructionType()) {
            case A_INSTRUCTION -> symbol = current.substring(1);
            case L_INSTRUCTION -> {
                if (!current.endsWith(")")) {
                    throw new IllegalArgumentException("rótulo sem ')': '" + current + "'");
                }
                symbol = current.substring(1, current.length() - 1);
            }
            default -> throw new IllegalStateException(
                    "symbol() só vale para A-instruction ou rótulo: '" + current + "'");
        }
        if (symbol.isEmpty()) {
            throw new IllegalArgumentException("símbolo vazio: '" + current + "'");
        }
        return symbol;
    }

    /** Parte {@code dest} de uma C-instruction ({@code ""} se não houver). Ex.: {@code MD=M+1} → {@code "MD"}. */
    public String dest() {
        int eq = current.indexOf('=');
        return eq >= 0 ? current.substring(0, eq) : "";
    }

    /** Parte {@code comp} de uma C-instruction (sempre presente). Ex.: {@code D;JGT} → {@code "D"}. */
    public String comp() {
        int start = current.indexOf('=') + 1; // 0 quando não há '='
        int semi = current.indexOf(';');
        int end = semi >= 0 ? semi : current.length();
        return current.substring(start, end);
    }

    /** Parte {@code jump} de uma C-instruction ({@code ""} se não houver). Ex.: {@code 0;JMP} → {@code "JMP"}. */
    public String jump() {
        int semi = current.indexOf(';');
        return semi >= 0 ? current.substring(semi + 1) : "";
    }
}
