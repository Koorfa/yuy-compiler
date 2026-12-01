package codegen;

/**
 * Builds Jasmin source text and buffers methods until their JVM limits are known.
 */
public final class JasminWriter {
    private final StringBuilder output = new StringBuilder();
    private String methodHeader;
    private StringBuilder methodBody;

    /**
     * Appends a class-level Jasmin directive.
     *
     * @param line the directive to write
     * @throws CodeGenException if a method is active or the directive is empty
     */
    public void directive(String line) {
        if (methodHeader != null) {
            throw new CodeGenException("Class-level directive inside a method");
        }
        output.append(requireText(line, "directive")).append('\n');
    }

    /**
     * Starts buffering a new Jasmin method.
     *
     * @param signature the method modifiers, name, and descriptor
     * @throws CodeGenException if a method is already active or the signature is empty
     */
    public void beginMethod(String signature) {
        if (methodHeader != null) {
            throw new CodeGenException("Previous method is not finished");
        }
        methodHeader = ".method " + requireText(signature, "method signature");
        methodBody = new StringBuilder();
    }

    /**
     * Appends an indented instruction to the active method.
     *
     * @param text the Jasmin instruction
     * @throws CodeGenException if no method is active or the instruction is empty
     */
    public void instruction(String text) {
        requireMethod();
        methodBody.append("    ")
                .append(requireText(text, "instruction"))
                .append('\n');
    }

    /**
     * Appends an instruction to the active method.
     *
     * @param instruction the Jasmin instruction
     */
    public void emit(String instruction) {
        instruction(instruction);
    }

    /**
     * Appends a label to the active method.
     *
     * @param name the label name
     * @throws CodeGenException if no method is active or the label is invalid
     */
    public void label(String name) {
        requireMethod();
        String validName = requireText(name, "label");

        if (!validName.matches("[A-Za-z_$][A-Za-z0-9_$]*")) {
            throw new CodeGenException("Invalid Jasmin label: " + validName);
        }

        methodBody.append(validName).append(":\n");
    }

    /**
     * Appends a label to the active method.
     *
     * @param label the label name
     */
    public void emitLabel(String label) {
        label(label);
    }

    /**
     * Emits an integer constant using an instruction suitable for its value.
     *
     * @param value the integer constant
     */
    public void emitLdc(int value) {
        if (value == -1) {
            emit("iconst_m1");
        } else if (value >= 0 && value <= 5) {
            emit("iconst_" + value);
        } else if (value >= -128 && value <= 127) {
            emit("bipush " + value);
        } else if (value >= -32768 && value <= 32767) {
            emit("sipush " + value);
        } else {
            emit("ldc " + value);
        }
    }

    /**
     * Emits a double constant using {@code ldc2_w}.
     *
     * @param value the real constant
     */
    public void emitLdc2_w(double value) {
        emit("ldc2_w " + value);
    }

    /**
     * Writes the buffered method with its stack and local variable limits.
     *
     * @param maxStack the maximum operand stack size in JVM slots
     * @param maxLocals the required number of local variable slots
     * @throws CodeGenException if no method is active or a limit is negative
     */
    public void endMethod(int maxStack, int maxLocals) {
        requireMethod();

        if (maxStack < 0 || maxLocals < 0) {
            throw new CodeGenException("Negative JVM stack/local limit");
        }

        output.append(methodHeader).append('\n');
        output.append("    .limit stack ").append(maxStack).append('\n');
        output.append("    .limit locals ").append(maxLocals).append('\n');
        output.append(methodBody);
        output.append(".end method\n\n");

        methodHeader = null;
        methodBody = null;
    }

    /**
     * Gets the completed Jasmin source.
     *
     * @return the generated source text
     * @throws CodeGenException if a method is still active
     */
    public String getCode() {
        if (methodHeader != null) {
            throw new CodeGenException(
                    "Cannot read output before ending the method"
            );
        }
        return output.toString();
    }

    /**
     * Clears generated output and discards any active method.
     */
    public void clear() {
        output.setLength(0);
        methodHeader = null;
        methodBody = null;
    }

    private void requireMethod() {
        if (methodHeader == null) {
            throw new CodeGenException("No active Jasmin method");
        }
    }

    private static String requireText(String text, String role) {
        if (text == null || text.isBlank()) {
            throw new CodeGenException("Empty " + role);
        }
        return text.strip();
    }
}
