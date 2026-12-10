package com.xy.optigui_reforged.filter;

import java.util.Iterator;
import java.util.List;
import java.util.function.BiFunction;

/**
 * A post-processor filter, which changes the output of the given sub-filter.
 *
 * @param <TInput>           The type the filter accepts
 * @param <TSubFilterResult> The type the sub-filter returns
 * @param <TResult>          The type the filter returns
 * @see PreProcessorFilter
 */
public class PostProcessorFilter<TInput, TSubFilterResult, TResult>
        implements IFilter<TInput, TResult>, Iterable<IFilter<TInput, ? extends TSubFilterResult>> {
    private final IFilter<TInput, ? extends TSubFilterResult> filter;
    private final String transformDescription;
    private final BiFunction<TInput, TSubFilterResult, TResult> transform;

    /**
     * @param filter               The sub-filter to evaluate
     * @param transformDescription Textual description of {@code transform} for the dump
     * @param transform            Transforms the result; takes the input and the result of {@code filter}
     */
    public PostProcessorFilter(
            IFilter<TInput, ? extends TSubFilterResult> filter,
            String transformDescription,
            BiFunction<TInput, TSubFilterResult, TResult> transform
    ) {
        this.filter = filter;
        this.transformDescription = transformDescription;
        this.transform = transform;
    }

    /**
     * Creates a post-processor filter with a constant result, returned when the sub-filter matches.
     *
     * @param filter The sub-filter to evaluate
     * @param result The constant result
     */
    public PostProcessorFilter(IFilter<TInput, ? extends TSubFilterResult> filter, TResult result) {
        this(filter, "Set result to `" + result + "`", (input, subFilterResult) -> subFilterResult != null ? result : null);
    }

    @Override
    public TResult evaluate(TInput input) {
        return transform.apply(input, filter.evaluate(input));
    }

    @Override
    public Iterator<IFilter<TInput, ? extends TSubFilterResult>> iterator() {
        return List.<IFilter<TInput, ? extends TSubFilterResult>>of(filter).iterator();
    }

    @Override
    public String toString() {
        return getClass().getName() + ", transform: " + transformDescription;
    }
}
