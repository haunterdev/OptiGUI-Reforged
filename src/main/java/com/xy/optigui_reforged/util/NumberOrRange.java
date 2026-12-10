package com.xy.optigui_reforged.util;

import com.xy.optigui_reforged.filter.EqualityFilter;
import com.xy.optigui_reforged.filter.IFilter;
import com.xy.optigui_reforged.filter.RangeFilter;
import com.xy.optigui_reforged.filter.Unit;
import com.xy.optigui_reforged.internal.util.Util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Represents an integer, or a start- and stop-inclusive integer range.
 * Syntax: {@code 5}, {@code -5}, {@code 2-8}, {@code 3-} (at least 3), {@code (-10)-(-2)}.
 */
public abstract sealed class NumberOrRange permits NumberOrRange.Number, NumberOrRange.Range {
    private static final Pattern REGEX =
            Pattern.compile("^(?:(?<start>\\d+|\\(-?\\d+\\))-(?<end>\\d+|\\(-?\\d+\\))?|(?<value>-?\\d+))$");

    /**
     * Converts the current number or range to a filter.
     */
    public abstract IFilter<Integer, Unit> toFilter();

    /**
     * Represents an integral number.
     */
    public static final class Number extends NumberOrRange {
        public final int value;

        public Number(int value) {
            this.value = value;
        }

        @Override
        public IFilter<Integer, Unit> toFilter() {
            return new EqualityFilter<>(value);
        }

        @Override
        public String toString() {
            return Integer.toString(value);
        }
    }

    /**
     * Represents a start- and stop-inclusive integer range.
     * {@code end} is {@code null} if there is no upper bound.
     */
    public static final class Range extends NumberOrRange {
        public final int start;
        public final Integer end;

        public Range(int start, Integer end) {
            this.start = start;
            this.end = end;
        }

        @Override
        public IFilter<Integer, Unit> toFilter() {
            return end == null ? RangeFilter.atLeast(start) : RangeFilter.between(start, end);
        }

        @Override
        public String toString() {
            String startString = start < 0 ? "(" + start + ")" : Integer.toString(start);
            String endString;
            if (end == null) endString = "";
            else if (end < 0) endString = "(" + end + ")";
            else endString = Integer.toString(end);
            return startString + "-" + endString;
        }
    }

    /**
     * Parses a number or range, or returns {@code null} if the text is malformed.
     */
    public static NumberOrRange tryParse(String numberRange) {
        Matcher result = REGEX.matcher(numberRange);
        if (!result.matches()) return null;

        Integer start = toIntOrNull(trimParenthesesOrNull(result.group("start")));
        Integer end = toIntOrNull(trimParenthesesOrNull(result.group("end")));
        Integer value = toIntOrNull(result.group("value"));

        if (value == null) {
            if (start == null) return null;
            return new Range(start, end);
        }
        return new Number(value);
    }

    private static String trimParenthesesOrNull(String s) {
        return s == null ? null : Util.trimParentheses(s);
    }

    private static Integer toIntOrNull(String s) {
        if (s == null) return null;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
