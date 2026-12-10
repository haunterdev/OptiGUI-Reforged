package com.xy.optigui_reforged.filter;

import java.util.Iterator;
import java.util.List;

/**
 * Forwards evaluation to the given filter if the input is not {@code null}; otherwise returns {@code inputNullResult}.
 *
 * @param <TInput>  The type the given filter accepts
 * @param <TResult> The type the filter returns
 */
public class InputNullGuardFilter<TInput, TResult> implements IFilter<TInput, TResult>, Iterable<IFilter<TInput, TResult>> {
    private final TResult inputNullResult;
    private final IFilter<TInput, TResult> filter;

    public InputNullGuardFilter(TResult inputNullResult, IFilter<TInput, TResult> filter) {
        this.inputNullResult = inputNullResult;
        this.filter = filter;
    }

    @Override
    public TResult evaluate(TInput input) {
        return input == null ? inputNullResult : filter.evaluate(input);
    }

    @Override
    public Iterator<IFilter<TInput, TResult>> iterator() {
        return List.of(filter).iterator();
    }

    @Override
    public String toString() {
        return getClass().getName() + ", result on null: " + inputNullResult;
    }
}
