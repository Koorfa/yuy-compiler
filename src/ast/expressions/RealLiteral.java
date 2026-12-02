package ast.expressions;

/**
 * Represents a real literal in the AST.
 */
public class RealLiteral extends Primary {

    private final double value;

    /**
     * Creates a real literal.
     *
     * @param value the literal value
     */
    public RealLiteral(double value) {
        this.value = value;
    }

    /**
     * Gets the literal value.
     *
     * @return the stored value
     */
    public double getValue() {
        return value;
    }

    /**
     * Prints this expression and its AST children, if any.
     *
     * @param indent indentation to prepend to each printed line
     */
    @Override
    public void print(String indent) {
        System.out.println(indent + "RealLiteral: " + value + annotations());
    }
}