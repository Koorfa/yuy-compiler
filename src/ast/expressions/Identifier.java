package ast.expressions;

import semantic.Symbol;

/**
 * Represents a reference to a named entity.
 */
public class Identifier extends ModifiablePrimary {

    private final String name;

    /**
     * The symbol resolved during semantic analysis, or {@code null} before resolution.
     */
    public Symbol resolvedSymbol;

    /**
     * Gets the identifier name.
     *
     * @return the identifier name
     */
    public String getName() { return name; }

    /**
     * Creates an identifier expression.
     *
     * @param name the identifier name
     */
    public Identifier(String name) {
        this.name = name;
    }

    /**
     * Prints this expression and its AST children, if any.
     *
     * @param indent indentation to prepend to each printed line
     */
    @Override
    public void print(String indent) {
        String symInfo = (resolvedSymbol != null) ? " [symbol=" + resolvedSymbol.getName() + "]" : "";
        System.out.println(indent + "Identifier: " + name + annotations() + symInfo);
    }
}