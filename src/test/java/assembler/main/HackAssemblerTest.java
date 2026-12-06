package assembler.main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Testes de integração: programas completos em src/test/resources/programas. */
class HackAssemblerTest {

    private static List<String> resource(String name) throws IOException {
        InputStream in = HackAssemblerTest.class.getResourceAsStream("/programas/" + name);
        if (in == null) {
            throw new IOException("recurso de teste não encontrado: " + name);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            return reader.lines().toList();
        }
    }

    private static List<String> assemble(String asm) throws IOException {
        return new HackAssembler().assemble(resource(asm));
    }

    // ---------- Etapa 1: programas sem símbolos ----------

    @Test
    void soma() throws IOException {
        assertEquals(resource("Soma.hack"), assemble("Soma.asm"));
    }

    @Test
    void maiorSemSimbolos() throws IOException {
        assertEquals(resource("Maior.hack"), assemble("MaiorL.asm"));
    }

    @Test
    void contagemSemSimbolos() throws IOException {
        assertEquals(resource("Contagem.hack"), assemble("ContagemL.asm"));
    }

    // ---------- Etapa 2: programas com símbolos ----------

    @Test
    void maiorComSimbolos() throws IOException {
        assertEquals(resource("Maior.hack"), assemble("Maior.asm"));
    }

    @Test
    void contagemComSimbolos() throws IOException {
        assertEquals(resource("Contagem.hack"), assemble("Contagem.asm"));
    }

    @Test
    void versoesComESemSimbolosSaoIdenticas() throws IOException {
        assertEquals(assemble("MaiorL.asm"), assemble("Maior.asm"));
        assertEquals(assemble("ContagemL.asm"), assemble("Contagem.asm"));
    }

    @Test
    void rotuloUsadoAntesDaDeclaracao() {
        List<String> hack = new HackAssembler().assemble(List.of(
                "@FIM",      // 0: usado antes de declarado -> endereço 2, não variável
                "0;JMP",     // 1
                "(FIM)",
                "@FIM",      // 2
                "0;JMP"));   // 3
        assertEquals("0000000000000010", hack.get(0));
        assertEquals("0000000000000010", hack.get(2));
    }

    @Test
    void variaveisAlocadasAPartirDe16NaOrdemDeAparicao() {
        List<String> hack = new HackAssembler().assemble(List.of(
                "@a", "@b", "@a", "@R5", "@c"));
        assertEquals(List.of(
                "0000000000010000",   // a = 16
                "0000000000010001",   // b = 17
                "0000000000010000",   // a de novo = 16
                "0000000000000101",   // R5 = 5 (pré-definido)
                "0000000000010010"),  // c = 18
                hack);
    }

    @Test
    void rotulosNaoGeramCodigo() {
        List<String> hack = new HackAssembler().assemble(List.of("(A)", "(B)", "@A", "(C)"));
        assertEquals(List.of("0000000000000000"), hack);
    }

    // ---------- Erros ----------

    @Test
    void erroInformaALinha() {
        AssemblyException e = assertThrows(AssemblyException.class,
                () -> new HackAssembler().assemble(List.of("@1", "", "D=D+D")));
        assertEquals(3, e.getLineNumber());
        assertTrue(e.getMessage().contains("comp inválido"));
    }

    @Test
    void valorMaiorQue15Bits() {
        assertThrows(AssemblyException.class,
                () -> new HackAssembler().assemble(List.of("@32768")));
    }

    @Test
    void rotuloDuplicado() {
        AssemblyException e = assertThrows(AssemblyException.class,
                () -> new HackAssembler().assemble(List.of("(X)", "@X", "(X)")));
        assertEquals(3, e.getLineNumber());
    }

    @Test
    void simboloQueComecaComDigito() {
        assertThrows(AssemblyException.class,
                () -> new HackAssembler().assemble(List.of("@1abc")));
    }
}
