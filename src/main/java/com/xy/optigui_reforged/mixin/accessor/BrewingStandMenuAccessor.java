package com.xy.optigui_reforged.mixin.accessor;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.BrewingStandMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Reads the brewing stand container behind the menu, for comparator output.
 */
@Mixin(BrewingStandMenu.class)
public interface BrewingStandMenuAccessor {
    @Accessor("brewingStand")
    Container optigui_reforged$getBrewingStand();
}
