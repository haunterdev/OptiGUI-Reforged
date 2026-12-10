package com.xy.optigui_reforged.filter;

import java.util.Objects;

/**
 * Returns a non-null value only when the input equals the expected value.
 *
 * @param <TInput> The type the filter accepts
 */
public class EqualityFilter<TInput> implements IFilter<TInput, Unit> {
    private final TInput expectedValue;

    public EqualityFilter(TInput expectedValue) {
        this.expectedValue = expectedValue;
    }

    @Override
    public Unit evaluate(TInput input) {
        return Objects.equals(input, expectedValue) ? Unit.INSTANCE : null;
    }

    @Override
    public String toString() {
        return getClass().getName() + ", expected value: " + expectedValue;
    }
}
