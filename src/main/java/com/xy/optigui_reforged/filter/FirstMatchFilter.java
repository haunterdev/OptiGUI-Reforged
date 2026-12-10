package com.xy.optigui_reforged.filter;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Returns the first non-null evaluation of the given filters, or {@code null} if none match or there are none.
 *
 * @param <TInput>  The type the filter accepts
 * @param <TResult> The type the filter returns
 */
public class FirstMatchFilter<TInput, TResult> implements IFilter<TInput, TResult>, Iterable<IFilter<TInput, ? extends TResult>> {
    private final Collection<? extends IFilter<TInput, ? extends TResult>> filters;

    public FirstMatchFilter(Collection<? extends IFilter<TInput, ? extends TResult>> filters) {
        this.filters = filters;
    }

    @SafeVarargs
    public FirstMatchFilter(IFilter<TInput, ? extends TResult>... filters) {
        this(List.of(filters));
    }

    @Override
    public TResult evaluate(TInput input) {
        for (IFilter<TInput, ? extends TResult> filter : filters) {
            TResult result = filter.evaluate(input);
            if (result != null) return result;
        }
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Iterator<IFilter<TInput, ? extends TResult>> iterator() {
        return (Iterator<IFilter<TInput, ? extends TResult>>) filters.iterator();
    }

    @Override
    public String toString() {
        return getClass().getName();
    }
}
