package com.xy.optigui_reforged.filter;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Logical OR between the given filters: a non-null result if any sub-filter returned non-null,
 * {@code null} if all of them returned {@code null}.
 *
 * @param <TInput> The type the filter accepts
 */
public class DisjunctionFilter<TInput> implements IFilter<TInput, Unit>, Iterable<IFilter<TInput, ?>> {
    private final Collection<? extends IFilter<TInput, ?>> filters;

    public DisjunctionFilter(Collection<? extends IFilter<TInput, ?>> filters) {
        this.filters = filters;
    }

    @SafeVarargs
    public DisjunctionFilter(IFilter<TInput, ?>... filters) {
        this(List.of(filters));
    }

    @Override
    public Unit evaluate(TInput input) {
        for (IFilter<TInput, ?> filter : filters) {
            if (filter.evaluate(input) != null) return Unit.INSTANCE;
        }
        return null;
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
