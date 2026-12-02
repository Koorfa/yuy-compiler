package ast.expressions;

/**
 * Represents a integer literal in the AST.
 */
public class IntegerLiteral extends Primary {

    private final int value;

    /**
     * Creates a integer literal.
     *
     * @param value the literal value
     */
    public IntegerLiteral(int value) {
        this.value = value;
    }

    /**
     * Gets the literal value.
     *
     * @return the stored value
     */
    public int getValue() {
        return value;
    }

    /**
     * Prints this expression and its AST children, if any.
     *
     * @param indent indentation to prepend to each printed line
     */
    @Override
    public void print(String indent) {
        System.out.println(indent + "IntegerLiteral: " + value + annotations());
    }
}