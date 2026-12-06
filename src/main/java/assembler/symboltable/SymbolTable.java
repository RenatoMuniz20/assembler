package assembler.symboltable;

import java.util.HashMap;
import java.util.Map;

/**
 * Tabela de símbolos: associa nomes (rótulos, variáveis e símbolos
 * pré-definidos) a endereços.
 *
 * <p>O pacote se chama {@code symboltable} (e não {@code symbol_table})
 * porque a convenção do Java é usar nomes de pacote só com letras minúsculas.
 */
public class SymbolTable {

    private final Map<String, Integer> table = new HashMap<>();

    /** Cria a tabela já com os símbolos pré-definidos da plataforma Hack. */
    public SymbolTable() {
        for (int i = 0; i <= 15; i++) {
            table.put("R" + i, i);
        }
        table.put("SP", 0);
        table.put("LCL", 1);
        table.put("ARG", 2);
        table.put("THIS", 3);
        table.put("THAT", 4);
        table.put("SCREEN", 16384);
        table.put("KBD", 24576);
    }

    /** Adiciona o par (símbolo, endereço). */
    public void addEntry(String symbol, int address) {
        table.put(symbol, address);
    }

    /** O símbolo já está na tabela? */
    public boolean contains(String symbol) {
        return table.containsKey(symbol);
    }

    /** Endereço associado ao símbolo. */
    public int getAddress(String symbol) {
        Integer address = table.get(symbol);
        if (address == null) {
            throw new IllegalArgumentException("símbolo não encontrado: '" + symbol + "'");
        }
        return address;
    }
}
