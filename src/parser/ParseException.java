package parser;

/**
 * Indicates an error encountered during syntax analysis.
 */
public class ParseException extends RuntimeException {

    /**
     * Creates a parsing exception.
     *
     * @param message the error description
     */
    public ParseException(String message) {
        super(message);
    }
}