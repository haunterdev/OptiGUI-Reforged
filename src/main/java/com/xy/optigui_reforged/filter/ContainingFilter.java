package com.xy.optigui_reforged.filter;

import java.util.Collection;
import java.util.Iterator;

/**
 * Returns a non-null value only if the given collection contains the input.
 *
 * @param <TInput> The type the filter accepts
 */
public class ContainingFilter<TInput> implements IFilter<TInput, Unit>, Iterable<TInput> {
    private final Collection<TInput> collection;

    public ContainingFilter(Collection<TInput> collection) {
        this.collection = collection;
    }

    @Override
    public Unit evaluate(TInput input) {
        return collection.contains(input) ? Unit.INSTANCE : null;
    }

    @Override
    public Iterator<TInput> iterator() {
        return collection.iterator();
    }

    @Override
    public String toString() {
        return getClass().getName();
    }
}
