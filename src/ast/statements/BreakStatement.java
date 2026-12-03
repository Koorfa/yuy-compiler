package ast.statements;

/**
 * Represents a break from the nearest enclosing loop.
 */
public class BreakStatement extends Statement {
    
    @Override
    public void print(String indent) {
        System.out.println(indent + "BreakStatement");
    }
}