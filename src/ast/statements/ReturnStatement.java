package ast.statements;
import ast.expressions.Expression;

/**
 * Represents a routine return statement.
 */
public class ReturnStatement extends Statement {
    /** Returned expression, or {@code null} for a void return. */
    public Expression value;

    /**
     * Creates a return statement.
     *
     * @param value returned expression, or {@code null}
     */
    public ReturnStatement(Expression value) {
        this.value = value;
    }
    
    @Override
    public void print(String indent) {
        System.out.println(indent + "ReturnStatement");
        value.print(indent + "  ");
    }
}