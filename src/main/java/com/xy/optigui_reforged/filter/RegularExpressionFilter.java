package com.xy.optigui_reforged.filter;

import java.util.regex.Pattern;

/**
 * Returns a non-null value only when the regex matches the whole input string.
 */
public class RegularExpressionFilter implements IFilter<String, Unit> {
    private final Pattern regex;

    public RegularExpressionFilter(Pattern regex) {
        this.regex = regex;
    }

    @Override
    public Unit evaluate(String input) {
        return regex.matcher(input).matches() ? Unit.INSTANCE : null;
    }

    @Override
    public String toString() {
        return getClass().getName() + ", regex: " + regex.pattern();
    }
}
