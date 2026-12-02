package ast.expressions;

import ast.declarations.VariableDeclaration;

/**
 * Represents access to a named field of a record.
 */
public class FieldAccess extends ModifiablePrimary {

    private final ModifiablePrimary target;
    private final String fieldName;

    /**
     * The field declaration resolved during semantic analysis, or {@code null} before resolution.
     */
    public VariableDeclaration resolvedFieldDeclaration;

    /**
     * Gets the target of the field access.
     *
     * @return the target expression
     */
    public ModifiablePrimary getTarget() {return target;}
    /**
     * Gets the field name.
     *
     * @return the field name
     */
    public String getFieldName() {return fieldName;}

    /**
     * Creates a field access expression.
     *
     * @param target the expression containing the field
     * @param fieldName the field name
     */
    public FieldAccess(ModifiablePrimary target, String fieldName) {
        this.target = target;
        this.fieldName = fieldName;
    }

    /**
     * Prints this expression and its AST children, if any.
     *
     * @param indent indentation to prepend to each printed line
     */
    @Override
    public void print(String indent) {
        String fieldInfo = (resolvedFieldDeclaration != null) ? " [resolved]" : "";
        System.out.println(indent + "FieldAccess: " + fieldName + annotations() + fieldInfo);
        target.print(indent + "    ");
    }
}