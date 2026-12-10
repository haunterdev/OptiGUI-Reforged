package com.xy.optigui_reforged.internal.filter;

import com.xy.optigui_reforged.filter.IFilter;
import com.xy.optigui_reforged.interaction.Interaction;
import net.minecraft.resources.ResourceLocation;

import java.util.Iterator;
import java.util.Map;

/**
 * Evaluates only the filters of the interacted container, then the container-independent ones (key {@code null}).
 */
public final class ContainerMapFilter implements IFilter<Interaction, ResourceLocation>, Iterable<IFilter<Interaction, ResourceLocation>> {
    private final Map<ResourceLocation, ContainerMapFirstMatchFilter> filters;

    public ContainerMapFilter(Map<ResourceLocation, ContainerMapFirstMatchFilter> filters) {
        this.filters = filters;
    }

    @Override
    public ResourceLocation evaluate(Interaction input) {
        ContainerMapFirstMatchFilter containerFilter = filters.get(input.container());
        ResourceLocation result = containerFilter != null ? containerFilter.evaluate(input) : null;
        if (result != null) return result;

        ContainerMapFirstMatchFilter anyFilter = filters.get(null);
        return anyFilter != null ? anyFilter.evaluate(input) : null;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Iterator<IFilter<Interaction, ResourceLocation>> iterator() {
        return (Iterator) filters.values().iterator();
    }

    @Override
    public String toString() {
        return getClass().getName();
    }
}
