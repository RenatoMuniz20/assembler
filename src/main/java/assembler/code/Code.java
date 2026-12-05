package assembler.code;

import static java.util.Map.entry;

import java.util.Map;

/**
 * Traduz os mnemônicos de uma instrução Hack para os seus bits.
 *
 * <p>É uma classe utilitária "pura": não guarda estado, só consulta tabelas.
 * As tabelas seguem a especificação do Assembly Hack (cap. 6 do livro
 * <i>The Elements of Computing Systems</i>).
 *
 * <pre>
 *   A-instruction:  0vvvvvvvvvvvvvvv
 *   C-instruction:  111a cccccc ddd jjj
 * </pre>
 */
public final class Code {

    /** Maior valor que cabe nos 15 bits de uma A-instruction. */
    public static final int MAX_ADDRESS = 32767;

    /** Campo comp: 7 bits ({@code a} + {@code c1..c6}). */
    private static final Map<String, String> COMP = Map.ofEntries(
            // a = 0 (operando A)
            entry("0",   "0101010"),
            entry("1",   "0111111"),
            entry("-1",  "0111010"),
            entry("D",   "0001100"),
            entry("A",   "0110000"),
            entry("!D",  "0001101"),
            entry("!A",  "0110001"),
            entry("-D",  "0001111"),
            entry("-A",  "0110011"),
            entry("D+1", "0011111"),
            entry("A+1", "0110111"),
            entry("D-1", "0001110"),
            entry("A-1", "0110010"),
            entry("D+A", "0000010"),
            entry("D-A", "0010011"),
            entry("A-D", "0000111"),
            entry("D&A", "0000000"),
            entry("D|A", "0010101"),
            // a = 1 (operando M = RAM[A])
            entry("M",   "1110000"),
            entry("!M",  "1110001"),
            entry("-M",  "1110011"),
            entry("M+1", "1110111"),
            entry("M-1", "1110010"),
            entry("D+M", "1000010"),
            entry("D-M", "1010011"),
            entry("M-D", "1000111"),
            entry("D&M", "1000000"),
            entry("D|M", "1010101"));

    /** Campo dest: 3 bits (A, D, M). DM e ADM são sinônimos de MD e AMD. */
    private static final Map<String, String> DEST = Map.ofEntries(
            entry("",    "000"),
            entry("M",   "001"),
            entry("D",   "010"),
            entry("MD",  "011"),
            entry("DM",  "011"),
            entry("A",   "100"),
            entry("AM",  "101"),
            entry("AD",  "110"),
            entry("AMD", "111"),
            entry("ADM", "111"));

    /** Campo jump: 3 bits (j1 = menor que zero, j2 = igual, j3 = maior). */
    private static final Map<String, String> JUMP = Map.ofEntries(
            entry("",    "000"),
            entry("JGT", "001"),
            entry("JEQ", "010"),
            entry("JGE", "011"),
            entry("JLT", "100"),
            entry("JNE", "101"),
            entry("JLE", "110"),
            entry("JMP", "111"));

    private Code() {
        // classe utilitária: não deve ser instanciada
    }

    /** Ex.: {@code comp("D+1")} devolve {@code "0011111"}. */
    public static String comp(String mnemonic) {
        return lookup(COMP, mnemonic, "comp");
    }

    /** Ex.: {@code dest("MD")} devolve {@code "011"}; sem dest ({@code ""}) devolve {@code "000"}. */
    public static String dest(String mnemonic) {
        return lookup(DEST, mnemonic, "dest");
    }

    /** Ex.: {@code jump("JGT")} devolve {@code "001"}; sem jump ({@code ""}) devolve {@code "000"}. */
    public static String jump(String mnemonic) {
        return lookup(JUMP, mnemonic, "jump");
    }

    /** Monta a C-instruction completa: {@code 111 + comp + dest + jump}. */
    public static String cInstruction(String dest, String comp, String jump) {
        return "111" + comp(comp) + dest(dest) + jump(jump);
    }

    /** Monta a A-instruction: {@code 0} seguido do valor em 15 bits. */
    public static String aInstruction(int value) {
        if (value < 0 || value > MAX_ADDRESS) {
            throw new IllegalArgumentException(
                    "valor fora do intervalo de 15 bits (0 a " + MAX_ADDRESS + "): " + value);
        }
        String bits = Integer.toBinaryString(value);
        return "0" + "0".repeat(15 - bits.length()) + bits;
    }

    private static String lookup(Map<String, String> table, String mnemonic, String field) {
        String bits = table.get(mnemonic);
        if (bits == null) {
            throw new IllegalArgumentException(field + " inválido: '" + mnemonic + "'");
        }
        return bits;
    }
}
