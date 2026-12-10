package com.xy.optigui_reforged.util;

import java.util.Stack;

/**
 * An indentation and tree formatter utility class.
 */
public final class TreeFormatter {
    private final StringBuilder builder = new StringBuilder();
    private final Stack<Boolean> styles = new Stack<>();

    /**
     * Indents the following lines by 1.
     */
    public void indent() {
        styles.push(true);
    }

    /**
     * Indents all code ran inside {@code function} by 1, then resets the indentation to the previous one.
     */
    public void indent(Runnable function) {
        indent();
        function.run();
        unindent();
    }

    /**
     * Unindents the following lines by 1.
     */
    public void unindent() {
        styles.pop();
    }

    /**
     * Appends a line to the tree with indentation.
     */
    public void append(String line) {
        append(line, false);
    }

    /**
     * Appends a line to the tree with indentation.
     *
     * @param line      The string to append
     * @param lastChild Whether {@code line} is the last child of the parent node (for different formatting)
     */
    public void append(String line, boolean lastChild) {
        if (lastChild) {
            styles.pop();
            styles.push(false);
        }

        for (int i = 0; i < styles.size() - 1; i++) {
            builder.append(styles.get(i) ? "│ " : "  ");
        }

        builder.append(lastChild ? "└─" : "├─");
        builder.append(line).append('\n');
    }

    @Override
    public String toString() {
        return builder.toString();
    }
}
