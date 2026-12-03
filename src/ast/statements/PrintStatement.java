package ast.statements;

import java.util.List;
import ast.expressions.Expression;

/**
 * Represents a statement that prints a list of expressions.
 */
public class PrintStatement extends Statement {
    /** Expressions printed from left to right. */
    public List<Expression> expressions;

    /**
     * Creates a print statement.
     *
     * @param expressions expressions to print
     */
    public PrintStatement(List<Expression> expressions) {
        this.expressions = expressions;
    }

    @Override 
    public void print(String indent) {
        System.out.println(indent + "PrintStatement");
        for (Expression expr : expressions) {
            expr.print(indent + "  ");
        }
    }
}
