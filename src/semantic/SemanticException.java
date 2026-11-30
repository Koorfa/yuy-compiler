package semantic;

/**
 * Indicates an error detected during semantic analysis.
 */
public class SemanticException extends RuntimeException {
    /**
     * Creates a semantic analysis exception.
     *
     * @param message the error description
     */
    public SemanticException(String message) {
        super(message);
    }
}