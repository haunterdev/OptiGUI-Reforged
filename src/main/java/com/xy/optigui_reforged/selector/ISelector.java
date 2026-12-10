package com.xy.optigui_reforged.selector;

import com.xy.optigui_reforged.filter.IFilter;
import com.xy.optigui_reforged.interaction.Interaction;

/**
 * Represents a selector, which creates {@link IFilter filters} from their text descriptions, when resources are (re)loaded
 * (when the game starts, the user changes resource packs, or presses F3+T).
 * <p>
 * Each filter accepts an interaction, processes it, and returns a result if a texture should be replaced, and if yes,
 * provides a replacement texture.
 *
 * @see com.xy.optigui_reforged.registry.SelectorRegistry
 */
public interface ISelector {
    /**
     * Parses the given selector and creates a filter from it, if possible.
     */
    IFilter<Interaction, ?> createFilter(String selector);

    /**
     * Gets the raw selector from the given interaction, which may be parsed by {@link #createFilter(String)}, or
     * {@code null}, if the selector is not available in the given interaction.
     *
     * @param interaction The interaction to export the selector's string representation from
     */
    String getRawSelector(Interaction interaction);
}
