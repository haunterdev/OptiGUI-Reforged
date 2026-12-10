package com.xy.optigui_reforged.filter;

import com.xy.optigui_reforged.util.TreeFormatter;

import java.util.Iterator;

/**
 * Functional interface for filtering.
 * <p>
 * When used as a lambda, it dumps as its class name only.
 * If the filter evaluates sub-filters, implement {@link Iterable} to show them in the dumped tree.
 *
 * @param <TInput>  The type the filter accepts
 * @param <TResult> The type the filter returns
 */
@FunctionalInterface
public interface IFilter<TInput, TResult> {
    /**
     * Evaluates the filter with the given value. A {@code null} result means no match.
     * <p>
     * All filters are assumed to be deterministic (return the same value for the same input).
     *
     * @param input The value the filter should evaluate
     */
    TResult evaluate(TInput input);

    /**
     * Formats the current filter as a tree, and returns the formatted string.
     */
    default String dump() {
        return dump(this, new TreeFormatter(), true);
    }

    private static String dump(IFilter<?, ?> filter, TreeFormatter writer, boolean last) {
        writer.indent();
        writer.append(filter.toString(), last);

        if (filter instanceof Iterable<?> iterable) {
            Iterator<?> it = iterable.iterator();
            while (it.hasNext()) {
                Object next = it.next();
                if (next instanceof IFilter<?, ?> child) {
                    dump(child, writer, !it.hasNext());
                } else {
                    writer.indent();
                    writer.append(String.valueOf(next), !it.hasNext());
                    writer.unindent();
                }
            }
        }

        writer.unindent();

        return writer.toString();
    }
}
