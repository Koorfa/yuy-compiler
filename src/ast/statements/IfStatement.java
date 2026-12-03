package ast.statements;

import ast.Body;
import ast.expressions.Expression;

/**
 * Represents a conditional statement.
 */
public class IfStatement extends Statement {
    /** Condition controlling the branch. */
    public Expression condition;
    /** Statements executed when the condition is true. */
    public Body thenBody;
    /** Statements executed when the condition is false, or {@code null}. */
    public Body elseBody;

    /**
     * Creates a conditional statement.
     *
     * @param condition branch condition
     * @param thenBody true branch
     * @param elseBody false branch, or {@code null}
     */
    public IfStatement(Expression condition, Body thenBody, Body elseBody) {
        this.condition = condition;
        this.thenBody = thenBody;
        this.elseBody = elseBody;
    }

    @Override 
    public void print(String indent) {
        System.out.println(indent + "IfStatement");
        System.out.println(indent + "  Condition:");
        condition.print(indent + "    ");
        System.out.println(indent + "  Then:");
        thenBody.print(indent + "    ");
        if (elseBody != null) {
            System.out.println(indent + "  Else:");
            elseBody.print(indent + "    ");
        }
    }
}
