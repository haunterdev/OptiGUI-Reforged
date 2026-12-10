package com.xy.optigui_reforged.filter;

/**
 * Returns a non-null value only when the input number is within the defined inclusive range.
 *
 * @see #atLeast(int)
 * @see #atMost(int)
 * @see #between(int, int)
 */
public final class RangeFilter implements IFilter<Integer, Unit> {
    private final int min;
    private final int max;

    private RangeFilter(int min, int max) {
        this.min = min;
        this.max = max;
    }

    @Override
    public Unit evaluate(Integer input) {
        return input >= min && input <= max ? Unit.INSTANCE : null;
    }

    @Override
    public String toString() {
        return getClass().getName() + ", range: " + min + ".." + max;
    }

    /**
     * Matches when the input number is at least {@code min}.
     */
    public static RangeFilter atLeast(int min) {
        return new RangeFilter(min, Integer.MAX_VALUE);
    }

    /**
     * Matches when the input number is at most {@code max}.
     */
    public static RangeFilter atMost(int max) {
        return new RangeFilter(Integer.MIN_VALUE, max);
    }

    /**
     * Matches when {@code min <= input <= max}.
     */
    public static RangeFilter between(int min, int max) {
        return new RangeFilter(min, max);
    }
}
