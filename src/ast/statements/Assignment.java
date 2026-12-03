package ast.statements;

import ast.expressions.Expression;
import ast.expressions.ModifiablePrimary;

/**
 * Represents assignment of a value to a modifiable expression.
 */
public class Assignment extends Statement {
    /** Assignment target. */
    public ModifiablePrimary target;
    /** Value assigned to the target. */
    public Expression value;

    /**
     * Creates an assignment statement.
     *
     * @param target assignment target
     * @param value assigned value
     */
    public Assignment(ModifiablePrimary target, Expression value) {
        this.target = target;
        this.value = value;
    }

    @Override 
    public void print(String indent) {
        System.out.println(indent + "Assignment");
        System.out.println(indent + "  target:");
        target.print(indent + "    ");
        System.out.println(indent + "  value:");
        value.print(indent + "    ");
    }
}
