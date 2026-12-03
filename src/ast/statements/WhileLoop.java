package ast.statements;

import ast.Body;
import ast.expressions.Expression;

/**
 * Represents a while-loop statement.
 */
public class WhileLoop extends Statement {
    /** Condition evaluated before each loop iteration. */
    public Expression condition;
    /** Statements executed while the condition is true. */
    public Body body;

    /**
     * Creates a while-loop statement.
     *
     * @param condition loop condition
     * @param body loop body
     */
    public WhileLoop(Expression condition, Body body) {
        this.condition = condition;
        this.body = body;
    }

    @Override 
    public void print(String indent) {
        System.out.println(indent + "WhileLoop");
        System.out.println(indent + "  Condition:");
        condition.print(indent + "    ");
        System.out.println(indent + "  Body:");
        body.print(indent + "    ");
    }
}
