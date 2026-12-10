package com.xy.optigui_reforged.mixin.accessor;

import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Reads the open page and page count of a book and quill screen.
 */
@Mixin(BookEditScreen.class)
public interface BookEditScreenAccessor {
    @Accessor("currentPage")
    int optigui_reforged$getCurrentPage();
    @Invoker("getNumPages")
    int optigui_reforged$getNumPages();
}
