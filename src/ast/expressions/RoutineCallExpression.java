package ast.expressions;

import java.util.List;
import semantic.Symbol;

/**
 * Represents a routine call used as an expression.
 */
public class RoutineCallExpression extends Primary {

    private final String name;
    private final List<Expression> arguments;

    /**
     * The routine symbol resolved during semantic analysis, or {@code null} before resolution.
     */
    public Symbol resolvedSymbol;

    /**
     * Gets the routine name.
     *
     * @return the routine name
     */
    public String getName() {return name;}
    /**
     * Gets the call arguments.
     *
     * @return the argument expressions in call order
     */
    public List<Expression> getArguments() {return arguments;} 
    
    /**
     * Creates a routine call expression.
     *
     * @param name the routine name
     * @param arguments the argument expressions in call order
     */
    public RoutineCallExpression(String name, List<Expression> arguments) {
        this.name = name;
        this.arguments = arguments;
    }

    /**
     * Prints this expression and its AST children, if any.
     *
     * @param indent indentation to prepend to each printed line
     */
    @Override
    public void print(String indent) {
        String symInfo = (resolvedSymbol != null) ? " [symbol=" + resolvedSymbol.getName() + "]" : "";
        System.out.println(indent + "RoutineCallExpression: " + name + annotations() + symInfo);

        for (Expression argument : arguments) {
            argument.print(indent + "    ");
        }
    }
}