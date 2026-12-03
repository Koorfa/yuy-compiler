package ast;


import ast.declarations.Declaration;
import java.util.List;

/**
 * Represents the root of a Yuy compilation unit.
 */
public class Program extends ASTNode {
    /** Top-level declarations in source order. */
    public List<Declaration> declarations;

    /**
     * Creates a program with the supplied top-level declarations.
     *
     * @param declarations top-level declarations
     */
    public Program(List<Declaration> declarations) {
        this.declarations = declarations;
    }

    @Override
    public void print(String indent) {
        System.out.println(indent + "Program");
        for (Declaration decl : declarations) {
            decl.print(indent + "  ");
        }
    }
}