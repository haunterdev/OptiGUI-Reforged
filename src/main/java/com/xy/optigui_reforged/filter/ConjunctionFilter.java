package com.xy.optigui_reforged.filter;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Logical AND between the given filters: a non-null result if all sub-filters returned non-null,
 * {@code null} if any of them returned {@code null}.
 *
 * @param <TInput> The type the filter accepts
 */
public class ConjunctionFilter<TInput> implements IFilter<TInput, Unit>, Iterable<IFilter<TInput, ?>> {
    private final Collection<? extends IFilter<TInput, ?>> filters;

    public ConjunctionFilter(Collection<? extends IFilter<TInput, ?>> filters) {
        this.filters = filters;
    }

    @SafeVarargs
    public ConjunctionFilter(IFilter<TInput, ?>... filters) {
        this(List.of(filters));
    }

    @Override
    public Unit evaluate(TInput input) {
        for (IFilter<TInput, ?> filter : filters) {
            if (filter.evaluate(input) == null) return null;
        }
        return Unit.INSTANCE;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Iterator<IFilter<TInput, ?>> iterator() {
        return (Iterator<IFilter<TInput, ?>>) filters.iterator();
    }

    @Override
    public String toString() {
        return getClass().getName();
    }
}
