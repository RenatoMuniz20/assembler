package assembler.main;

/** Erro no programa {@code .asm}, com o número da linha onde ele aparece. */
public class AssemblyException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int lineNumber;

    public AssemblyException(int lineNumber, String message) {
        super("linha " + lineNumber + ": " + message);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
