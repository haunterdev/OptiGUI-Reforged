package com.xy.optigui_reforged.filter;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * A filter, which forwards evaluation to the given filter if the check returns {@code true}.
 * Otherwise, the result is {@code falseResult}.
 *
 * @param <TInput>  The type the given filter accepts
 * @param <TResult> The type the filter returns
 */
public class ConditionalFilter<TInput, TResult> implements IFilter<TInput, TResult>, Iterable<IFilter<TInput, TResult>> {
    private final Predicate<TInput> check;
    private final TResult falseResult;
    private final IFilter<TInput, TResult> filter;

    /**
     * @param check       Decides if the evaluation is forwarded to {@code filter} or returns {@code falseResult}
     * @param falseResult The result when the check is {@code false}
     * @param filter      The filter to evaluate
     */
    public ConditionalFilter(Predicate<TInput> check, TResult falseResult, IFilter<TInput, TResult> filter) {
        this.check = check;
        this.falseResult = falseResult;
        this.filter = filter;
    }

    @Override
    public TResult evaluate(TInput input) {
        return check.test(input) ? filter.evaluate(input) : falseResult;
    }

    @Override
    public Iterator<IFilter<TInput, TResult>> iterator() {
        return List.of(filter).iterator();
    }

    @Override
    public String toString() {
        return getClass().getName() + ", result if check is false: " + falseResult;
    }

    /**
     * Creates a filter, which passes an {@link Optional}'s value to {@code filter} if it is present.
     *
     * @param notPresentResult The result when the input is not present
     * @param filter           The filter to evaluate
     */
    public static <TInput, TResult> ConditionalFilter<Optional<TInput>, TResult> optional(
            TResult notPresentResult,
            IFilter<TInput, TResult> filter
    ) {
        return new ConditionalFilter<>(
                Optional::isPresent,
                notPresentResult,
                new PreProcessorFilter<>(Optional::get, "Get optional value", filter)
        );
    }
}
