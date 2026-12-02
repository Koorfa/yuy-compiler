package semantic;

import ast.declarations.Declaration;
import ast.types.Type;

import java.util.Collections;
import java.util.List;

/**
 * Represents a declared entity and its semantic information.
 */
public class Symbol {
    private final String name;
    private Type type;
    private final SymbolCategory category;
    private List<Type> parameterTypes;
    private Declaration declaration;

    /**
     * Creates a symbol for a variable, type, or routine.
     *
     * @param name the entity name
     * @param type the entity type or routine return type, which may be {@code null}
     * @param category the entity category
     * @param parameterTypes the routine parameter types, or {@code null} when absent
     * @param declaration the associated declaration, or {@code null} for an implicit entity
     */
    public Symbol(
            String name,
            Type type,
            SymbolCategory category,
            List<Type> parameterTypes,
            Declaration declaration
    ) {
        this.name = name;
        this.type = type;
        this.category = category;
        this.parameterTypes = parameterTypes == null
                ? Collections.emptyList()
                : parameterTypes;
        this.declaration = declaration;
    }

    /**
     * Gets the symbol name.
     *
     * @return the entity name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the current type of the symbol.
     *
     * @return the type, or {@code null} when absent or not yet inferred
     */
    public Type getType() {
        return type;
    }

    /**
     * Updates the symbol type.
     *
     * @param type the new type
     */
    public void setType(Type type) {
        this.type = type;
    }

    /**
     * Gets the symbol category.
     *
     * @return the entity category
     */
    public SymbolCategory getCategory() {
        return category;
    }

    /**
     * Gets the parameter types of the symbol.
     *
     * @return the parameter types in declaration order
     */
    public List<Type> getParameterTypes() {
        return parameterTypes;
    }

    /**
     * Updates the routine parameter types.
     *
     * @param parameterTypes the new parameter types, or {@code null} for an empty list
     */
    public void setParameterTypes(List<Type> parameterTypes) {
        this.parameterTypes = parameterTypes == null
                ? Collections.emptyList()
                : parameterTypes;
    }

    /**
     * Gets the declaration associated with the symbol.
     *
     * @return the declaration, or {@code null} for an implicit entity
     */
    public Declaration getDeclaration() {
        return declaration;
    }

    /**
     * Updates the declaration associated with the symbol.
     *
     * @param declaration the new declaration
     */
    public void setDeclaration(Declaration declaration) {
        this.declaration = declaration;
    }
}