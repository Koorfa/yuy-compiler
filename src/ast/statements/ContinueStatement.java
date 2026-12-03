package ast.statements;

/**
 * Represents a continue to the next iteration of the nearest loop.
 */
public class ContinueStatement extends Statement {
    
    @Override
    public void print(String indent) {
        System.out.println(indent + "ContinueStatement");
    }
}