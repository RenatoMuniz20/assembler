package assembler.code;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CodeTest {

    @ParameterizedTest(name = "comp({0}) = {1}")
    @CsvSource({
        // a = 0
        "0,   0101010", "1,   0111111", "-1,  0111010",
        "D,   0001100", "A,   0110000", "!D,  0001101",
        "!A,  0110001", "-D,  0001111", "-A,  0110011",
        "D+1, 0011111", "A+1, 0110111", "D-1, 0001110",
        "A-1, 0110010", "D+A, 0000010", "D-A, 0010011",
        "A-D, 0000111", "D&A, 0000000", "D|A, 0010101",
        // a = 1
        "M,   1110000", "!M,  1110001", "-M,  1110011",
        "M+1, 1110111", "M-1, 1110010", "D+M, 1000010",
        "D-M, 1010011", "M-D, 1000111", "D&M, 1000000",
        "D|M, 1010101"
    })
    void comp(String mnemonic, String bits) {
        assertEquals(bits, Code.comp(mnemonic));
    }

    @ParameterizedTest(name = "dest(''{0}'') = {1}")
    @CsvSource({
        "'',  000", "M,   001", "D,   010", "MD,  011", "DM,  011",
        "A,   100", "AM,  101", "AD,  110", "AMD, 111", "ADM, 111"
    })
    void dest(String mnemonic, String bits) {
        assertEquals(bits, Code.dest(mnemonic));
    }

    @ParameterizedTest(name = "jump(''{0}'') = {1}")
    @CsvSource({
        "'',  000", "JGT, 001", "JEQ, 010", "JGE, 011",
        "JLT, 100", "JNE, 101", "JLE, 110", "JMP, 111"
    })
    void jump(String mnemonic, String bits) {
        assertEquals(bits, Code.jump(mnemonic));
    }

    @Test
    void cInstructionDoEnunciado() {
        // MD=M+1 -> 111 + 1110111 + 011 + 000
        assertEquals("1111110111011000", Code.cInstruction("MD", "M+1", ""));
    }

    @Test
    void cInstructionComJump() {
        // D;JGT -> 111 + 0001100 + 000 + 001
        assertEquals("1110001100000001", Code.cInstruction("", "D", "JGT"));
    }

    @Test
    void aInstruction() {
        assertEquals("0000000000000000", Code.aInstruction(0));
        assertEquals("0000000000010101", Code.aInstruction(21));
        assertEquals("0100000000000000", Code.aInstruction(16384));
        assertEquals("0111111111111111", Code.aInstruction(32767));
    }

    @Test
    void aInstructionForaDoIntervalo() {
        assertThrows(IllegalArgumentException.class, () -> Code.aInstruction(32768));
        assertThrows(IllegalArgumentException.class, () -> Code.aInstruction(-1));
    }

    @Test
    void mnemonicosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> Code.comp("D+D"));
        assertThrows(IllegalArgumentException.class, () -> Code.dest("X"));
        assertThrows(IllegalArgumentException.class, () -> Code.jump("JXX"));
    }
}
