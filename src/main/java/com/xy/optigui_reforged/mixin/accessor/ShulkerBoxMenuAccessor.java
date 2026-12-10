package com.xy.optigui_reforged.mixin.accessor;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Reads the shulker box container behind the menu, for comparator output.
 */
@Mixin(ShulkerBoxMenu.class)
public interface ShulkerBoxMenuAccessor {
    @Accessor("container")
    Container optigui_reforged$getContainer();
}
