package com.xy.optigui_reforged.mixin.accessor;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.HopperMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Reads the hopper container behind the menu, for comparator output.
 */
@Mixin(HopperMenu.class)
public interface HopperMenuAccessor {
    @Accessor("hopper")
    Container optigui_reforged$getHopper();
}
