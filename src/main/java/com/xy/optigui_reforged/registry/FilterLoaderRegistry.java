package com.xy.optigui_reforged.registry;

import com.xy.optigui_reforged.resource.IFilterLoader;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Registry holding filter loaders, iterated in registration order.
 */
public final class FilterLoaderRegistry {
    private static final Set<IFilterLoader> RESOURCE_LOADERS = new LinkedHashSet<>();

    private FilterLoaderRegistry() {
    }

    /**
     * Registers a filter loader.
     *
     * @param resourceLoader The filter loader instance
     */
    public static void register(IFilterLoader resourceLoader) {
        RESOURCE_LOADERS.add(resourceLoader);
    }

    public static Iterator<IFilterLoader> iterator() {
        return RESOURCE_LOADERS.iterator();
    }

    public static Iterable<IFilterLoader> all() {
        return RESOURCE_LOADERS;
    }
}
