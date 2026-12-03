package ast.statements;

import java.util.List;
import ast.expressions.Expression;

/**
 * Represents a routine call used as a statement.
 */
public class RoutineCallStatement extends Statement {
    /** Name of the called routine. */
    public String name;
    /** Argument expressions passed to the routine. */
    public List<Expression> arguments;

    /**
     * Creates a routine call statement.
     *
     * @param name routine name
     * @param arguments argument expressions
     */
    public RoutineCallStatement(String name, List<Expression> arguments) {
        this.name = name;
        this.arguments = arguments;
    }

    @Override 
    public void print(String indent) {
        System.out.println(indent + "RoutineCallStatement: " + name);
        for (Expression arg : arguments) {
            arg.print(indent + "  ");
        }
    }
}
