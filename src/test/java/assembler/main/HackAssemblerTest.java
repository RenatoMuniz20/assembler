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
}
