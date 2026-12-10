package com.xy.optigui_reforged.internal.selector;

import com.xy.optigui_reforged.filter.DisjunctionFilter;
import com.xy.optigui_reforged.filter.IFilter;
import com.xy.optigui_reforged.filter.PreProcessorFilter;
import com.xy.optigui_reforged.filter.Unit;
import com.xy.optigui_reforged.interaction.Interaction;
import com.xy.optigui_reforged.internal.util.Util;
import com.xy.optigui_reforged.selector.ISelector;
import com.xy.optigui_reforged.util.NumberOrRange;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * A selector whose value is a blank-separated list. Each element is parsed on its own; if any element fails to parse,
 * {@link #parseFailed(Collection)} throws with all the failed elements.
 */
abstract class AbstractListSelector<T> implements ISelector {
    protected abstract T parseSelector(String selector);

    /**
     * Throws an exception naming the elements that failed to parse.
     */
    protected abstract void parseFailed(Collection<String> invalidSelectors);

    protected abstract IFilter<Interaction, ?> createListFilter(Collection<T> parsedSelectors);

    protected abstract Object transformInteraction(Interaction interaction);

    @Override
    public final IFilter<Interaction, ?> createFilter(String selector) {
        List<String> parts = Util.splitIgnoreEmpty(selector, ' ', '\t');
        if (parts == null) return null;

        List<T> parsed = Util.mapNotNull(parts, this::parseSelector, this::parseFailed);
        return createListFilter(parsed);
    }

    @Override
    public final String getRawSelector(Interaction interaction) {
        Object value = transformInteraction(interaction);
        return value == null ? null : value.toString();
    }

    static RuntimeException invalid(String what, Collection<String> invalidSelectors) {
        return new RuntimeException(what + Util.joinNotFound(invalidSelectors));
    }

    static List<IFilter<Integer, Unit>> toFilters(Collection<NumberOrRange> numbers) {
        List<IFilter<Integer, Unit>> filters = new ArrayList<>(numbers.size());
        for (NumberOrRange number : numbers) filters.add(number.toFilter());
        return filters;
    }

    /**
     * Base for selectors that parse a list of numbers and ranges and match any of them.
     */
    abstract static class NumberList extends AbstractListSelector<NumberOrRange> {
        private final String errorPrefix;
        private final String description;

        NumberList(String errorPrefix, String description) {
            this.errorPrefix = errorPrefix;
            this.description = description;
        }

        @Override
        protected final NumberOrRange parseSelector(String selector) {
            return NumberOrRange.tryParse(selector);
        }

        @Override
        protected final void parseFailed(Collection<String> invalidSelectors) {
            throw invalid(errorPrefix, invalidSelectors);
        }

        @Override
        protected final IFilter<Interaction, ?> createListFilter(Collection<NumberOrRange> parsedSelectors) {
            return PreProcessorFilter.nullGuarded(
                    this::transformInteraction,
                    description,
                    null,
                    new DisjunctionFilter<>(toFilters(parsedSelectors))
            );
        }

        @Override
        protected abstract Integer transformInteraction(Interaction interaction);
    }
}
