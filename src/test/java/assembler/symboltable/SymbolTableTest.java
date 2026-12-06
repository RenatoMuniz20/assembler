package assembler.symboltable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SymbolTableTest {

    @Test
    void registradoresR0aR15() {
        SymbolTable st = new SymbolTable();
        for (int i = 0; i <= 15; i++) {
            assertEquals(i, st.getAddress("R" + i));
        }
    }

    @Test
    void demaisPredefinidos() {
        SymbolTable st = new SymbolTable();
        assertEquals(0, st.getAddress("SP"));
        assertEquals(1, st.getAddress("LCL"));
        assertEquals(2, st.getAddress("ARG"));
        assertEquals(3, st.getAddress("THIS"));
        assertEquals(4, st.getAddress("THAT"));
        assertEquals(16384, st.getAddress("SCREEN"));
        assertEquals(24576, st.getAddress("KBD"));
    }

    @Test
    void adicionaEConsulta() {
        SymbolTable st = new SymbolTable();
        assertFalse(st.contains("LOOP"));
        st.addEntry("LOOP", 4);
        assertTrue(st.contains("LOOP"));
        assertEquals(4, st.getAddress("LOOP"));
    }

    @Test
    void diferenciaMaiusculasDeMinusculas() {
        SymbolTable st = new SymbolTable();
        assertTrue(st.contains("R1"));
        assertFalse(st.contains("r1"));
    }

    @Test
    void simboloDesconhecido() {
        assertThrows(IllegalArgumentException.class, () -> new SymbolTable().getAddress("x"));
    }
}
