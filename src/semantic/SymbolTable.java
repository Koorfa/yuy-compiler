package semantic;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Maintains a stack of lexical scopes and resolves symbols with shadowing.
 */
public class SymbolTable {

    private final Deque<Map<String, Symbol>> scopes = new ArrayDeque<>();

    /**
     * Creates a symbol table with an initial global scope.
     */
    public SymbolTable() {
        enterScope();
    }

    /**
     * Pushes a new empty lexical scope.
     */
    public void enterScope() {
        scopes.push(new HashMap<>());
    }

    /**
     * Removes the innermost lexical scope.
     *
     * @throws SemanticException if attempting to remove the global scope
     */
    public void exitScope() {
        if (scopes.size() <= 1) {
            throw new SemanticException("Cannot exit global scope");
        }

        scopes.pop();
    }

    /**
     * Registers a symbol in the current scope.
     *
     * @param symbol the symbol to register
     * @throws SemanticException if the name is already declared in the current scope
     */
    public void add(Symbol symbol) {
        Map<String, Symbol> currentScope = scopes.peek();

        if (currentScope.containsKey(symbol.getName())) {
            throw new SemanticException(
                    "Duplicate declaration: " + symbol.getName()
            );
        }

        currentScope.put(symbol.getName(), symbol);
    }

    /**
     * Looks up a name only in the innermost scope.
     *
     * @param name the entity name
     * @return the matching symbol, or {@code null} if absent
     */
    public Symbol lookupCurrentScope(String name) {
        return scopes.peek().get(name);
    }

    /**
     * Searches scopes from innermost to outermost, respecting shadowing.
     *
     * @param name the entity name
     * @return the nearest matching symbol, or {@code null} if absent
     */
    public Symbol lookup(String name) {
        for (Map<String, Symbol> scope : scopes) {
            Symbol symbol = scope.get(name);

            if (symbol != null) {
                return symbol;
            }
        }

        return null;
    }
}