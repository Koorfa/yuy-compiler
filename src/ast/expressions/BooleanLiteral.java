package ast.expressions;

/**
 * Represents a boolean literal in the AST.
 */
public class BooleanLiteral extends Primary {

    private final boolean value;

    /**
     * Creates a boolean literal.
     *
     * @param value the literal value
     */
    public BooleanLiteral(boolean value) {
        this.value = value;
    }

    /**
     * Gets the literal value.
     *
     * @return the stored value
     */
    public boolean getValue() {
        return value;
    }

    /**
     * Prints this expression and its AST children, if any.
     *
     * @param indent indentation to prepend to each printed line
     */
    @Override
    public void print(String indent) {
        System.out.println(indent + "BooleanLiteral: " + value + annotations());
    }
}