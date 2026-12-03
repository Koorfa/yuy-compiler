package ast.statements;

import ast.Body;
import ast.expressions.Expression;

/**
 * Represents an indexed for-loop statement.
 */
public class ForLoop extends Statement {
    /** Name of the loop variable. */
    public String variable;
    /** Inclusive starting expression. */
    public Expression start;
    /** Inclusive ending expression. */
    public Expression end;
    /** Whether iteration proceeds in reverse. */
    public boolean reverse;
    /** Statements executed on each iteration. */
    public Body body;

    /**
     * Creates a for-loop statement.
     *
     * @param variable loop variable name
     * @param start starting expression
     * @param end ending expression
     * @param reverse whether iteration is reversed
     * @param body loop body
     */
    public ForLoop(String variable, Expression start, Expression end,
            boolean reverse, Body body) {
        this.variable = variable;
        this.start = start;
        this.end = end;
        this.reverse = reverse;
        this.body = body;
    }

    @Override
    public void print(String indent) {
        System.out.println(indent + "ForLoop");
        System.out.println(indent + "  Variable:");
        System.out.println(indent + "    " + variable);
        System.out.println(indent + "  Start:");
        start.print(indent + "    ");
        if (end != null) {
            System.out.println(indent + "  End:");
            end.print(indent + "    ");
        }
        System.out.println(indent + "  Reverse: " + reverse);
        System.out.println(indent + "  Body:");
        body.print(indent + "    ");
    }
}
