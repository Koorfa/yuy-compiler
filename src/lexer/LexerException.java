package lexer;

/**
 * Reports an error encountered while scanning Yuy source text.
 */
public class LexerException extends RuntimeException {
    /**
     * Creates a lexer exception with a diagnostic message.
     *
     * @param message description of the lexer error
     */
    public LexerException(String message) {
        super(message);
    }
}