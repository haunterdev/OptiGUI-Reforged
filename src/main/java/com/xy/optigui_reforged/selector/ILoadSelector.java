package com.xy.optigui_reforged.selector;

/**
 * A load selector: accepts the string representation of a selector, parses and evaluates it, and returns whether
 * the resource should be loaded. It may throw if the value is malformed.
 *
 * @see com.xy.optigui_reforged.registry.LoadSelectorRegistry
 */
@FunctionalInterface
public interface ILoadSelector {
    boolean test(String selectorValue);
}
