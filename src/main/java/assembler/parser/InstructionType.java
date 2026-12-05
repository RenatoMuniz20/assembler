package assembler.parser;

/** Os três tipos de linha útil de um programa Assembly Hack. */
public enum InstructionType {
    /** {@code @valor} ou {@code @símbolo}. */
    A_INSTRUCTION,
    /** {@code dest=comp;jump}, com dest e jump opcionais. */
    C_INSTRUCTION,
    /** Declaração de rótulo {@code (XXX)}: não gera código. */
    L_INSTRUCTION
}
