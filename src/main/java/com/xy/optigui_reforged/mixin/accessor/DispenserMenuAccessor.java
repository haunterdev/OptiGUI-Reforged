package com.xy.optigui_reforged.mixin.accessor;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.DispenserMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Reads the dispenser container behind the menu, for comparator output.
 */
@Mixin(DispenserMenu.class)
public interface DispenserMenuAccessor {
    @Accessor("dispenser")
    Container optigui_reforged$getDispenser();
}
