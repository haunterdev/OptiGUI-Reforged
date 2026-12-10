package com.xy.optigui_reforged.registry;

import com.xy.optigui_reforged.selector.ILoadSelector;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registry holding registered load selectors.
 * <p>
 * Load selectors decide which resources should be loaded as filters, when the resources are (re)loaded (when the game
 * starts, the user changes resource packs, or presses F3+T).
 * <p>
 * Each load selector accepts the string representation of a selector, parses and evaluates it, and returns a boolean
 * indicating if the resource should be loaded.
 */
public final class LoadSelectorRegistry {
    private static final Map<String, ILoadSelector> LOAD_SELECTORS = new LinkedHashMap<>();

    private LoadSelectorRegistry() {
    }

    /**
     * Tries to register the given load selector with the given key.
     *
     * @param selectorKey The key (as in key-value pair) to register a load selector for
     * @param selector    The load selector instance
     * @return {@code true} if the registration was successful, {@code false} if there was a selector or load selector
     * registered for the given key
     */
    public static boolean tryRegister(String selectorKey, ILoadSelector selector) {
        if (contains(selectorKey) || SelectorRegistry.contains(selectorKey)) return false;

        LOAD_SELECTORS.put(selectorKey, selector);
        return true;
    }

    /**
     * Registers the given load selector with the given key or throws an exception, if there was a selector or load
     * selector registered for the given key.
     */
    public static void register(String selectorKey, ILoadSelector selector) {
        if (!tryRegister(selectorKey, selector)) {
            throw new IllegalStateException("A selector or load selector for `" + selectorKey + "` has already been registered");
        }
    }

    /**
     * Checks if a load selector has been registered for the given key.
     */
    public static boolean contains(String selectorKey) {
        return LOAD_SELECTORS.containsKey(selectorKey);
    }

    /**
     * Gets the load selector associated with the given key, or {@code null}, if there was none.
     */
    public static ILoadSelector get(String selectorKey) {
        return LOAD_SELECTORS.get(selectorKey);
    }

    /**
     * All registered load selectors in registration order.
     */
    public static Map<String, ILoadSelector> all() {
        return Collections.unmodifiableMap(LOAD_SELECTORS);
    }
}
