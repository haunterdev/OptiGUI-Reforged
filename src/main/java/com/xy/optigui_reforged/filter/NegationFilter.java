package com.xy.optigui_reforged.filter;

import java.util.Iterator;
import java.util.List;

/**
 * Returns {@code null} if the given filter returns non-null, and a non-null value if it returns {@code null}.
 *
 * @param <TInput> The type the filter accepts
 */
public class NegationFilter<TInput> implements IFilter<TInput, Unit>, Iterable<IFilter<TInput, ?>> {
    private final IFilter<TInput, ?> filter;

    public NegationFilter(IFilter<TInput, ?> filter) {
        this.filter = filter;
    }

    @Override
    public Unit evaluate(TInput input) {
        return filter.evaluate(input) == null ? Unit.INSTANCE : null;
    }

    @Override
    public Iterator<IFilter<TInput, ?>> iterator() {
        return List.<IFilter<TInput, ?>>of(filter).iterator();
    }

    @Override
    public String toString() {
        return getClass().getName();
    }
}
