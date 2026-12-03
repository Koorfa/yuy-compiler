package ast;


import java.util.List;

/**
 * Represents a sequence of statements and declarations in a Yuy block.
 */
public class Body extends ASTNode {
    /** Nodes contained in the body, in source order. */
    public List<ASTNode> nodes;

    /**
     * Creates a body with the supplied nodes.
     *
     * @param nodes statements or declarations in the body
     */
    public Body(List<ASTNode> nodes) {
        this.nodes = nodes;
    }

    @Override
    public void print(String indent) {
        for (ASTNode node : nodes) {
            node.print(indent);
        }
    }
}