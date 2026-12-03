package ast.statements;

import ast.ASTNode;

/**
 * Base type for executable Yuy statements.
 */
public abstract class Statement extends ASTNode {
    @Override
    public abstract void print(String indent);
}
