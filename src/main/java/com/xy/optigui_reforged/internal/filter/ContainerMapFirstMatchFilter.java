package com.xy.optigui_reforged.internal.filter;

import com.xy.optigui_reforged.filter.FirstMatchFilter;
import com.xy.optigui_reforged.filter.IFilter;
import com.xy.optigui_reforged.interaction.Interaction;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;

/**
 * The first-match filter of one container's filters, labelled with the container for the dump.
 */
public final class ContainerMapFirstMatchFilter extends FirstMatchFilter<Interaction, ResourceLocation> {
    private final ResourceLocation container;

    public ContainerMapFirstMatchFilter(ResourceLocation container, Collection<? extends IFilter<Interaction, ResourceLocation>> filters) {
        super(filters);
        this.container = container;
    }

    @Override
    public String toString() {
        return getClass().getName() + ", container: " + container;
    }
}
