package codegen;

/**
 * Indicates an error encountered during JVM code generation.
 */
public class CodeGenException extends RuntimeException {

    /**
     * Creates a code generation exception.
     *
     * @param message the error description
     */
    public CodeGenException(String message) {
        super(message);
    }

    /**
     * Creates a code generation exception with an underlying cause.
     *
     * @param message the error description
     * @param cause the underlying exception
     */
    public CodeGenException(String message, Throwable cause) {
        super(message, cause);
    }
}
