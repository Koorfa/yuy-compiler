package ast;

/**
 * Base type for nodes in the Yuy abstract syntax tree.
 */
public abstract class ASTNode {
    /**
     * Prints this node and its children for debugging or diagnostics.
     *
     * @param indent indentation prefix for the printed output
     */
    public abstract void print(String indent);

}
