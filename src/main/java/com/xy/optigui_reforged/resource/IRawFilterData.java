package com.xy.optigui_reforged.resource;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Set;

/**
 * Represents unprocessed filter data.
 */
public interface IRawFilterData {
    /**
     * The priority of the created filter in the evaluation chain. Higher priority means earlier evaluation.
     */
    default int priority() {
        return 0;
    }

    /**
     * The originating resource.
     */
    ResourceLocation resource();

    /**
     * The identifier of the container (if applicable). If this is {@code null}, the resulting filter will be evaluated
     * after the matching container's filters.
     */
    ResourceLocation container();

    /**
     * The set of textures the filter can replace.
     */
    Set<ResourceLocation> replaceableTextures();

    /**
     * The replacement texture of the filter.
     */
    ResourceLocation replacementTexture();

    /**
     * The raw selector data as key-value pairs.
     */
    Iterable<Map.Entry<String, String>> rawSelectorData();
}
