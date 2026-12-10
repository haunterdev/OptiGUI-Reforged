package com.xy.optigui_reforged.util;

import com.xy.optigui_reforged.mixin.accessor.AbstractFurnaceMenuAccessor;
import com.xy.optigui_reforged.mixin.accessor.BookViewScreenAccessor;
import com.xy.optigui_reforged.mixin.accessor.BrewingStandMenuAccessor;
import com.xy.optigui_reforged.mixin.accessor.DispenserMenuAccessor;
import com.xy.optigui_reforged.mixin.accessor.HopperMenuAccessor;
import com.xy.optigui_reforged.mixin.accessor.ShulkerBoxMenuAccessor;
import net.minecraft.client.gui.screens.inventory.LecternScreen;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;

/**
 * Computes the redstone comparator output a container or lectern would give, from its open screen.
 */
public final class RedstoneComparatorUtil {
    private RedstoneComparatorUtil() {
    }

    /**
     * Computes the comparator output based on the menu's inventory, or {@code null} for unsupported menus.
     */
    public static Integer getRedstoneComparatorOutput(AbstractContainerMenu menu) {
        Container container;
        if (menu instanceof BrewingStandMenu) container = ((BrewingStandMenuAccessor) menu).optigui_reforged$getBrewingStand();
        else if (menu instanceof AbstractFurnaceMenu) container = ((AbstractFurnaceMenuAccessor) menu).optigui_reforged$getContainer();
        else if (menu instanceof ChestMenu chestMenu) container = chestMenu.getContainer();
        else if (menu instanceof DispenserMenu) container = ((DispenserMenuAccessor) menu).optigui_reforged$getDispenser();
        else if (menu instanceof HopperMenu) container = ((HopperMenuAccessor) menu).optigui_reforged$getHopper();
        else if (menu instanceof ShulkerBoxMenu) container = ((ShulkerBoxMenuAccessor) menu).optigui_reforged$getContainer();
        else return null;

        return AbstractContainerMenu.getRedstoneSignalFromContainer(container);
    }

    /**
     * Computes the comparator output of a lectern based on its screen.
     */
    public static int getRedstoneComparatorOutput(LecternScreen screen) {
        BookViewScreenAccessor book = (BookViewScreenAccessor) screen;
        int pageCount = book.optigui_reforged$getNumPages();
        int pageIndex = book.optigui_reforged$getCurrentPage();
        float f = pageCount > 1 ? (float) pageIndex / ((float) pageCount - 1.0f) : 1.0f;
        return Mth.floor(f * 14.0f) + 1;
    }
}
