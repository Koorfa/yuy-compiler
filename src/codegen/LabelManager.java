package codegen;

/**
 * Generates unique labels for emitted Jasmin control-flow constructs.
 */
public class LabelManager {
    private int nextId;

    /** Resets label generation to the beginning of the label sequence. */
    public void reset() {
        nextId = 0;
    }

    /**
     * Creates a new label using the supplied prefix.
     *
     * @param prefix label prefix, or {@code null} or empty for "label"
     * @return a unique Jasmin label
     */
    public String getNewLabel(String prefix) {
        if (prefix == null || prefix.isEmpty()) {
            prefix = "label";
        }
        return prefix + "_" + nextId++;
    }
}