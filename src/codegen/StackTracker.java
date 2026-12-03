package codegen;

import java.util.List;
import java.util.Stack;

/**
 * Tracks JVM operand-stack types and maximum depth during code generation.
 */
public class StackTracker {
    private final Stack<String> stack = new Stack<>();
    private int currentDepth;
    private int maxDepth;

    /**
     * Immutable snapshot of JVM operand-stack types.
     */
    public static final class StackState {
        private final List<String> types;

        private StackState(List<String> types) {
            this.types = List.copyOf(types);
        }
    }

    /** Clears the tracked operand stack and depth counters. */
    public void reset() {
        stack.clear();
        currentDepth = 0;
        maxDepth = 0;
    }

    /**
     * Pushes a JVM operand type onto the tracked stack.
     *
     * @param type JVM type descriptor
     */
    public void push(String type) {
        if (type == null || type.isEmpty()) {
            throw new IllegalArgumentException("Stack type cannot be empty");
        }
        stack.push(type);
        adjust(wordSize(type));
    }

    /**
     * Removes and returns the top stack type.
     *
     * @return removed JVM type descriptor
     * @throws CodeGenException when the stack is empty
     */
    public String pop() {
        if (stack.isEmpty()) {
            throw new CodeGenException("Stack underflow in StackTracker");
        }
        String type = stack.pop();
        adjust(-wordSize(type));
        return type;
    }

    /**
     * Reads the top stack type without removing it.
     *
     * @return top JVM type descriptor
     * @throws CodeGenException when the stack is empty
     */
    public String peek() {
        if (stack.isEmpty()) {
            throw new CodeGenException("Cannot peek an empty operand stack");
        }
        return stack.peek();
    }

    /**
     * Adjusts the tracked JVM word depth.
     *
     * @param wordDelta positive or negative stack depth change
     * @throws CodeGenException when adjustment would produce a negative depth
     */
    public void adjust(int wordDelta) {
        int nextDepth = currentDepth + wordDelta;
        if (nextDepth < 0) {
            throw new CodeGenException("Operand stack underflow: depth became " + nextDepth);
        }
        currentDepth = nextDepth;
        maxDepth = Math.max(maxDepth, currentDepth);
    }

    /**
     * Captures the current stack state.
     *
     * @return snapshot that can later restore this state
     */
    public StackState snapshot() {
        return new StackState(stack);
    }

    /**
     * Restores a previously captured stack state.
     *
     * @param state state to restore
     */
    public void restore(StackState state) {
        if (state == null) {
            throw new IllegalArgumentException("Stack state cannot be null");
        }

        stack.clear();
        stack.addAll(state.types);
        currentDepth = 0;
        for (String type : stack) {
            currentDepth += wordSize(type);
        }
    }

    /**
     * Verifies that the stack exactly matches an expected state.
     *
     * @param expected expected stack state
     * @param location diagnostic location
     * @throws CodeGenException when stack types differ
     */
    public void assertCompatible(
            StackState expected,
            String location) {

        if (expected == null) {
            throw new IllegalArgumentException("Expected stack state cannot be null");
        }

        if (!stack.equals(expected.types)) {
            throw new CodeGenException("Incompatible operand stack at " + location + ": expected " + expected.types + ", got " + stack);
        }
    }

    /**
     * Verifies the current stack depth.
     *
     * @param expected expected JVM word depth
     * @param location diagnostic location
     * @throws CodeGenException when the depth differs
     */
    public void assertDepth(int expected, String location) {
        if (currentDepth != expected) {
            throw new CodeGenException("Inconsistent stack depth at " + location + ": expected " + expected + ", got " + currentDepth);
        }
    }

    private int wordSize(String type) {
        return ("D".equals(type) || "J".equals(type)) ? 2 : 1;
    }

    /** @return number of types in the tracked stack */
    public int size() {
        return stack.size();
    }

    /** @return current operand-stack depth in JVM words */
    public int getDepth() {
        return currentDepth;
    }

    /** @return maximum operand-stack depth observed */
    public int getMaxDepth() {
        return maxDepth;
    }
}