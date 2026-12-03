package codegen;

import java.util.Objects;

/**
 * Stores the break and continue targets for an emitted loop.
 */
public final class LoopContext {
    private final String breakLabel;
    private final String continueLabel;

    /**
     * Creates loop target labels.
     *
     * @param breakLabel label for loop exit
     * @param continueLabel label for the next loop iteration
     */
    public LoopContext(String breakLabel, String continueLabel) {
        this.breakLabel = Objects.requireNonNull(breakLabel, "breakLabel");
        this.continueLabel = Objects.requireNonNull(continueLabel, "continueLabel");
    }

    /** @return label used to exit the loop */
    public String getBreakLabel() {
        return breakLabel;
    }

    /** @return label used to continue the loop */
    public String getContinueLabel() {
        return continueLabel;
    }
}
