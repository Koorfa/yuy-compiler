package lexer;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts Yuy source text into a sequence of lexical tokens
 */
public class Lexer {
    private final String source;
    private int position;
    private int line;
    private int column;

    /**
     * Creates a lexer for the source text
     *
     * @param source the source text to tokenize
     */
    public Lexer(String source) {
        this.source = source;
        this.position = 0;
        this.line = 1;
        this.column = 1;
    }

    /**
     * Scans the complete source and produces its tokens
     *
     * @return the tokens found in the source, ending with an EOF token
     * @throws LexerException when the source contains invalid lexical input
     */
    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();
        while (!isEOF()) {
            skipUnnecessary();
            if (isEOF())
                break;
            tokens.add(nextToken());
        }

        tokens.add(new Token(TokenType.EOF, "", line, column));
        return tokens;
    }

    /**
     * Reads the token beginning at the current source position
     *
     * @return the next token, or {@code null} after reporting an invalid character
     */
    private Token nextToken() {
        char c = peekChar();
        if (Character.isLetter(c)) {
            return readIdentifier();
        }

        if (Character.isDigit(c)) {
            return readNumber();
        }

        switch (c) {
            case '+':
                return makeToken(TokenType.PLUS, "+");
            case '-':
                return makeToken(TokenType.MINUS, "-");
            case '*':
                return makeToken(TokenType.MULTIPLY, "*");
            case '%':
                return makeToken(TokenType.MODULO, "%");
            case '(':
                return makeToken(TokenType.LEFT_PAREN, "(");
            case ')':
                return makeToken(TokenType.RIGHT_PAREN, ")");
            case '[':
                return makeToken(TokenType.LEFT_BRACKET, "[");
            case ']':
                return makeToken(TokenType.RIGHT_BRACKET, "]");
            case ';':
                return makeToken(TokenType.SEMICOLON, ";");
            case ',':
                return makeToken(TokenType.COMMA, ",");
            case ':':
                if (peekNextChar() == '=') {
                    takeForward();
                    return makeToken(TokenType.ASSIGN, ":=");
                }
                return makeToken(TokenType.COLON, ":");
            case '/':
                if (peekNextChar() == '=') {
                    takeForward();
                    return makeToken(TokenType.NOT_EQUAL, "/=");
                }
                return makeToken(TokenType.DIVIDE, "/");
            case '<':
                if (peekNextChar() == '=') {
                    takeForward();
                    return makeToken(TokenType.LESS_EQUAL, "<=");
                }
                return makeToken(TokenType.LESS, "<");

            case '>':
                if (peekNextChar() == '=') {
                    takeForward();
                    return makeToken(TokenType.GREATER_EQUAL, ">=");
                }
                return makeToken(TokenType.GREATER, ">");
            case '.':
                if (peekNextChar() == '.') {
                    takeForward();
                    return makeToken(TokenType.RANGE, "..");
                }
                return makeToken(TokenType.DOT, ".");
            case '=':
                if (peekNextChar() == '>') {
                    takeForward();
                    return makeToken(TokenType.ARROW, "=>");
                }
                return makeToken(TokenType.EQUAL, "=");
            default:
                error("Unexpected character: '" + c + "'");
                return null;
        }
    }

    /**
     * Reads an identifier or reserved keyword beginning at the current position
     *
     * @return the identifier or keyword token
     */
    private Token readIdentifier() {
        int startLine = line;
        int startColumn = column;
        StringBuilder sb = new StringBuilder();

        while (!isEOF()) {
            char c = peekChar();
            if (Character.isLetterOrDigit(c) || c == '_') {
                sb.append(takeForward());
            } else {
                break;
            }
        }

        String lexeme = sb.toString();
        TokenType type = Keywords.getTokenType(lexeme);
        if (type == null) {
            type = TokenType.IDENTIFIER;
        }
        return new Token(type, lexeme, startLine, startColumn);
    }

    /**
     * Reads an integer or real literal beginning at the current position
     *
     * @return the numeric literal token
     * @throws LexerException when the numeric literal is outside its supported range
     */
    private Token readNumber() {
        int startLine = line;
        int startColumn = column;
        StringBuilder sb = new StringBuilder();
        boolean isReal = false;

        while (!isEOF()) {
            char c = peekChar();
            if (Character.isDigit(c)) {
                sb.append(takeForward());
            } else if (c == '.' && !isReal) {
                if (peekNextChar() == '.') {
                    break;
                }
                isReal = true;
                sb.append(takeForward());
            } else {
                break;
            }
        }

        String lexeme = sb.toString();

        try {

            if (isReal) {
                double value = Double.parseDouble(lexeme);
                return new Token(TokenType.REAL_LITERAL, lexeme, startLine, startColumn, value);
            } else {
                int value = Integer.parseInt(lexeme);
                return new Token(TokenType.INTEGER_LITERAL, lexeme, startLine, startColumn, value);
            }
        } catch (NumberFormatException e) {
            error("Number too large: '" + lexeme + "'", startLine, startColumn);
            return null;
        }
    }

    /**
     * Reports a lexer error at the current source position
     *
     * @param message description of the lexical error
     * @throws LexerException always
     */
    private void error(String message) {
        throw new LexerException(
                "Lexer error at line " + line + ", column " + column + ": " + message);
    }

    /**
     * Reports a lexer error at an explicit source position
     *
     * @param message description of the lexical error
     * @param errorLine the source line of the error
     * @param errorColumn the source column of the error
     * @throws LexerException always
     */
    private void error(String message, int errorLine, int errorColumn) {
        throw new LexerException(
                "Lexer error at line " + errorLine + ", column " + errorColumn + ": " + message);
    }

    /**
     * Creates a token at the current source location and consumes its remaining
     * character. For two-character lexemes, the first character has already
     * been consumed by the caller.
     *
     * @param type the token category
     * @param lexeme the source text represented by the token
     * @return the constructed token
     */
    private Token makeToken(TokenType type, String lexeme) {
        int tokenLine = line;
        int tokenColumn = column;

        if (lexeme.length() == 2) {
            tokenColumn--;
        }

        Token token = new Token(type, lexeme, tokenLine, tokenColumn);
        takeForward();
        return token;
    }

    /**
     * Returns the character at the current position without consuming it.
     *
     * @return the current character, or {@code '\0'} at end of input
     */
    private char peekChar() {
        if (isEOF()) {
            return '\0';
        }
        return source.charAt(position);
    }

    /**
     * Returns the character immediately after the current position without
     * consuming it.
     *
     * @return the next character, or {@code '\0'} when no next character exists
     */
    private char peekNextChar() {
        if (position + 1 >= source.length()) {
            return '\0';
        }
        return source.charAt(position + 1);
    }

    /**
     * Consumes and returns the current character, updating the source position
     * and line and column counters.
     *
     * @return the consumed character, or {@code '\0'} at end of input
     */
    private char takeForward() {
        char c = peekChar();
        position++;
        if (c == '\n') {
            line++;
            column = 1;
        } else {
            column++;
        }
        return c;
    }

    /**
     * Consumes whitespace and {@code #}-to-end-of-line comments at the current
     * position.
     */
    private void skipUnnecessary() {
        while (!isEOF()) {
            char c = peekChar();
            if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
                takeForward();
            } else if (c == '#') {
                while (!isEOF() && peekChar() != '\n') {
                    takeForward();
                }
            } else {
                break;
            }
        }
    }

    /**
     * Checks whether the lexer has consumed the entire source.
     *
     * @return {@code true} when no source characters remain
     */
    private boolean isEOF() {
        return position >= source.length();
    }
}
