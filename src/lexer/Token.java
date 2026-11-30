package lexer;

/**
 * Represents a lexical token with its source text, position, and optional value.
 */
public class Token {
    private TokenType type;
    private String lexeme;
    private int line;
    private int column;
    private Object value;

    /**
     * Creates a token without an associated literal value.
     *
     * @param type the token type
     * @param lexeme the source text of the token
     * @param line the source line number
     * @param column the source column number
     */
    public Token(TokenType type, String lexeme, int line, int column) {
        this.type = type;
        this.lexeme = lexeme;
        this.line = line;
        this.column = column;
        this.value = null;
    }

    /**
     * Creates a token with an associated value.
     *
     * @param type the token type
     * @param lexeme the source text of the token
     * @param line the source line number
     * @param column the source column number
     * @param value the token value
     */
    public Token(TokenType type, String lexeme, int line, int column, Object value) {
        this.type = type;
        this.lexeme = lexeme;
        this.line = line;
        this.column = column;
        this.value = value;
    }

    /**
     * Gets the token type.
     *
     * @return the token type
     */
    public TokenType getType() {
        return type;
    }

    /**
     * Gets the original token text.
     *
     * @return the token lexeme
     */
    public String getLexeme() {
        return lexeme;
    }

    /**
     * Gets the source line number.
     *
     * @return the line number
     */
    public int getLine() {
        return line;
    }

    /**
     * Gets the source column number.
     *
     * @return the column number
     */
    public int getColumn() {
        return column;
    }

    /**
     * Gets the associated token value.
     *
     * @return the value, or {@code null} if none is present
     */
    public Object getValue() {
        return value;
    }

    /**
     * Formats the token for diagnostic output.
     *
     * @return the token type, lexeme, position, and value
     */
    @Override
    public String toString() {
        return type + " " + lexeme + " " + line + ":" + column + " " + value;
    }
}
