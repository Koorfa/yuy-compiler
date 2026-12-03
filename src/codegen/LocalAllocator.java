package codegen;

import semantic.Symbol;
import semantic.SymbolCategory;
import ast.types.PrimitiveType;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

/**
 * Assigns JVM local slots to symbols across nested lexical scopes.
 */
public class LocalAllocator {
    private final Stack<Map<Symbol, Integer>> scopes = new Stack<>();
    private final Stack<Integer> scopeSlotMarkers = new Stack<>();
    private int nextSlot;
    private int maxLocals;

    /** Creates an allocator with one root scope. */
    public LocalAllocator() {
        enterScope();
    }

    /** Clears all allocations and restores the root scope. */
    public void reset() {
        scopes.clear();
        scopeSlotMarkers.clear();
        nextSlot = 0;
        maxLocals = 0;
        enterScope();
    }

    /** Opens a nested local scope. */
    public void enterScope() {
        scopes.push(new HashMap<>());
        scopeSlotMarkers.push(nextSlot);
    }

    /**
     * Closes the innermost local scope.
     *
     * @throws IllegalStateException when the root scope would be exited
     */
    public void exitScope() {
        if (scopes.size() <= 1) {
            throw new IllegalStateException("Cannot exit the root local scope");
        }
        scopes.pop();
        nextSlot = scopeSlotMarkers.pop();
    }

    /**
     * Allocates a local slot using the symbol's JVM width.
     *
     * @param symbol variable symbol to allocate
     * @return assigned JVM local slot
     */
    public int allocate(Symbol symbol) {
        return allocate(symbol, slotWidth(symbol));
    }

    /**
     * Allocates a local slot with an explicit width.
     *
     * @param symbol variable symbol to allocate
     * @param width JVM slot width, either 1 or 2
     * @return assigned JVM local slot
     */
    public int allocate(Symbol symbol, int width) {
        validateSymbol(symbol);
        if (symbol.getCategory() != SymbolCategory.VARIABLE) {
            throw new CodeGenException("Only variable symbols can receive local slots: " + symbol.getName());
        }

        Map<Symbol, Integer> currentScope = scopes.peek();
        if (currentScope.containsKey(symbol)) {
            throw new CodeGenException("Local symbol already allocated in current scope: " + symbol.getName());
        }

        int slot = allocateSlots(width);
        currentScope.put(symbol, slot);
        return slot;
    }

    /**
     * Allocates a one-slot temporary local.
     *
     * @return assigned JVM local slot
     */
    public int allocateTemporary() {
        return allocateTemporary(1);
    }

    /**
     * Allocates a temporary local with an explicit width.
     *
     * @param width JVM slot width, either 1 or 2
     * @return assigned JVM local slot
     */
    public int allocateTemporary(int width) {
        return allocateSlots(width);
    }

    /**
     * Finds the allocated slot visible for a symbol.
     *
     * @param symbol symbol to look up
     * @return visible JVM local slot
     * @throws CodeGenException when no slot has been allocated
     */
    public int lookup(Symbol symbol) {
        validateSymbol(symbol);
        for (int i = scopes.size() - 1; i >= 0; i--) {
            Integer slot = scopes.get(i).get(symbol);
            if (slot != null) {
                return slot;
            }
        }
        throw new CodeGenException("No local slot allocated for symbol '" + symbol.getName() + "'");
    }

    /**
     * Checks whether a symbol is allocated in the current scope.
     *
     * @param symbol symbol to check
     * @return {@code true} when allocated in the current scope
     */
    public boolean containsInCurrentScope(Symbol symbol) {
        validateSymbol(symbol);
        return scopes.peek().containsKey(symbol);
    }

    /** @return maximum number of local slots allocated */
    public int getMaxLocals() {
        return maxLocals;
    }

    /** @return index of the next available local slot */
    public int getNextSlot() {
        return nextSlot;
    }

    /** @return number of currently active lexical scopes */
    public int getScopeDepth() {
        return scopes.size();
    }

    private int allocateSlots(int width) {
        if (width != 1 && width != 2) {
            throw new IllegalArgumentException("JVM slot width must be 1 or 2");
        }
        int slot = nextSlot;
        nextSlot += width;
        maxLocals = Math.max(maxLocals, nextSlot);
        return slot;
    }

    private int slotWidth(Symbol symbol) {
        if (symbol.getType() instanceof PrimitiveType primitive
                && "real".equalsIgnoreCase(primitive.typeName)) {
            return 2;
        }
        return 1;
    }

    private void validateSymbol(Symbol symbol) {
        if (symbol == null) {
            throw new IllegalArgumentException("Symbol cannot be null");
        }
    }
}
