package com.xy.optigui_reforged.registry;

import com.xy.optigui_reforged.selector.ISelector;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registry holding registered selectors. Iteration follows registration order, which is the line order of the
 * inspector output.
 */
public final class SelectorRegistry {
    private static final Map<String, ISelector> SELECTORS = new LinkedHashMap<>();

    private SelectorRegistry() {
    }

    /**
     * Tries to register the given selector with the given key.
     *
     * @param selectorKey The key (as in key-value pair) to register a selector for
     * @param selector    The selector instance
     * @return {@code true} if the registration was successful, {@code false} if there was a selector or load selector
     * registered for the given key
     */
    public static boolean tryRegister(String selectorKey, ISelector selector) {
        if (contains(selectorKey) || LoadSelectorRegistry.contains(selectorKey)) return false;

        SELECTORS.put(selectorKey, selector);
        return true;
    }

    /**
     * Registers the given selector with the given key or throws an exception, if there was a selector or load selector
     * registered for the given key.
     */
    public static void register(String selectorKey, ISelector selector) {
        if (!tryRegister(selectorKey, selector)) {
            throw new IllegalStateException("A selector or load selector for `" + selectorKey + "` has already been registered");
        }
    }

    /**
     * Checks if a selector has been registered for the given key.
     */
    public static boolean contains(String selectorKey) {
        return SELECTORS.containsKey(selectorKey);
    }

    /**
     * Gets the selector associated with the given key, or {@code null}, if there was none.
     */
    public static ISelector get(String selectorKey) {
        return SELECTORS.get(selectorKey);
    }

    /**
     * All registered selectors in registration order.
     */
    public static Map<String, ISelector> all() {
        return Collections.unmodifiableMap(SELECTORS);
    }
}
