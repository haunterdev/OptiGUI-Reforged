package com.xy.optigui_reforged.resource;

import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

import java.util.Collection;

/**
 * A resource loader for loading filters from resource packs.
 *
 * @see com.xy.optigui_reforged.registry.FilterLoaderRegistry
 */
public interface IFilterLoader {
    /**
     * Loads raw filter data from supported resources using the given resource manager.
     *
     * @param resourceManager The resource manager to load filters from
     * @param logger          The logger, which can be used for logging, and can provide insights about resource loading
     *                        errors
     */
    Collection<IRawFilterData> loadRawFilters(ResourceManager resourceManager, Logger logger);
}
