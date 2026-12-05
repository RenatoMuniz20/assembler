package assembler.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class ParserTest {

    /** Cria um parser já posicionado na única instrução da linha dada. */
    private static Parser on(String line) {
        Parser p = new Parser(List.of(line));
        p.advance();
        return p;
    }

    @Test
    void ignoraComentariosEspacosELinhasVazias() {
        Parser p = new Parser(List.of(
                "// comentário de linha inteira",
                "",
                "   @21   // comentário no fim",
                "\t D = M + 1 ",
                "   "));
        assertTrue(p.hasMoreInstructions());
        p.advance();
        assertEquals("@21", p.currentInstruction());
        assertEquals(3, p.lineNumber());
        p.advance();
        assertEquals("D=M+1", p.currentInstruction());
        assertEquals(4, p.lineNumber());
        assertFalse(p.hasMoreInstructions());
    }

    @Test
    void ignoraRetornoDeCarroDoWindows() {
        assertEquals("D;JGT", on("D;JGT\r").currentInstruction());
    }

    @Test
    void tiposDeInstrucao() {
        assertEquals(InstructionType.A_INSTRUCTION, on("@100").instructionType());
        assertEquals(InstructionType.A_INSTRUCTION, on("@LOOP").instructionType());
        assertEquals(InstructionType.L_INSTRUCTION, on("(LOOP)").instructionType());
        assertEquals(InstructionType.C_INSTRUCTION, on("D=M").instructionType());
        assertEquals(InstructionType.C_INSTRUCTION, on("0;JMP").instructionType());
    }

    @Test
    void simbolo() {
        assertEquals("100", on("@100").symbol());
        assertEquals("LOOP", on("@LOOP").symbol());
        assertEquals("LOOP", on("(LOOP)").symbol());
        assertEquals("Main.fim$1", on("(Main.fim$1)").symbol());
    }

    @Test
    void simboloInvalido() {
        assertThrows(IllegalArgumentException.class, () -> on("@").symbol());
        assertThrows(IllegalArgumentException.class, () -> on("(LOOP").symbol());
        assertThrows(IllegalStateException.class, () -> on("D=M").symbol());
    }

    @Test
    void decompoeInstrucaoCompleta() {
        Parser p = on("AMD=D+1;JGT");
        assertEquals("AMD", p.dest());
        assertEquals("D+1", p.comp());
        assertEquals("JGT", p.jump());
    }

    @Test
    void decompoeSoDestEComp() {
        Parser p = on("MD=M+1");
        assertEquals("MD", p.dest());
        assertEquals("M+1", p.comp());
        assertEquals("", p.jump());
    }

    @Test
    void decompoeSoCompEJump() {
        Parser p = on("0;JMP");
        assertEquals("", p.dest());
        assertEquals("0", p.comp());
        assertEquals("JMP", p.jump());
    }

    @Test
    void leArquivoComBomEFinalDeLinhaDoWindows() throws IOException {
        Path file = Files.createTempFile("parser-test", ".asm");
        try {
            Files.write(file, "﻿@2\r\nD=A\r\n".getBytes(StandardCharsets.UTF_8));
            Parser p = new Parser(file);
            p.advance();
            assertEquals("@2", p.currentInstruction());
            p.advance();
            assertEquals("D=A", p.currentInstruction());
            assertFalse(p.hasMoreInstructions());
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
