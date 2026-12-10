package com.xy.optigui_reforged.filter;

import java.util.Iterator;
import java.util.List;
import java.util.function.Function;

/**
 * A pre-processor filter, which applies a transform to the value before evaluating the sub-filter on it.
 *
 * @param <TInput>          The type this filter accepts
 * @param <TSubFilterInput> The type the sub-filter accepts
 * @param <TResult>         The type the filter returns
 * @see PostProcessorFilter
 * @see InputNullGuardFilter
 */
public class PreProcessorFilter<TInput, TSubFilterInput, TResult>
        implements IFilter<TInput, TResult>, Iterable<IFilter<TSubFilterInput, TResult>> {
    private final Function<TInput, TSubFilterInput> transform;
    private final String transformDescription;
    private final IFilter<TSubFilterInput, TResult> filter;

    /**
     * @param transform            Applied to the value before evaluating {@code filter}
     * @param transformDescription Textual description of {@code transform} for the dump
     * @param filter               The sub-filter to evaluate
     */
    public PreProcessorFilter(
            Function<TInput, TSubFilterInput> transform,
            String transformDescription,
            IFilter<TSubFilterInput, TResult> filter
    ) {
        this.transform = transform;
        this.transformDescription = transformDescription;
        this.filter = filter;
    }

    @Override
    public TResult evaluate(TInput input) {
        return filter.evaluate(transform.apply(input));
    }

    @Override
    public Iterator<IFilter<TSubFilterInput, TResult>> iterator() {
        return List.of(filter).iterator();
    }

    @Override
    public String toString() {
        return getClass().getName() + ", transform: " + transformDescription;
    }

    /**
     * Creates a pre-processor filter, which never passes {@code null} to {@code filter}.
     *
     * @param transform            The transform to apply
     * @param transformDescription Textual description of {@code transform} for the dump
     * @param inputNullResult      The result when the transformed value is {@code null}
     * @param filter               The sub-filter to evaluate
     */
    public static <TInput, TSubFilterInput, TResult> PreProcessorFilter<TInput, TSubFilterInput, TResult> nullGuarded(
            Function<TInput, TSubFilterInput> transform,
            String transformDescription,
            TResult inputNullResult,
            IFilter<TSubFilterInput, TResult> filter
    ) {
        return new PreProcessorFilter<>(transform, transformDescription, new InputNullGuardFilter<>(inputNullResult, filter));
    }
}
