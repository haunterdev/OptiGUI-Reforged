package com.xy.optigui_reforged.mixin;

import com.xy.optigui_reforged.internal.interaction.InteractionHandler;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Updates the book page properties of the current interaction after a book and quill changes page.
 */
@Mixin(BookEditScreen.class)
public abstract class BookEditScreenMixin {
    @Shadow
    private int currentPage;

    @Shadow
    private int getNumPages() {
        throw new AssertionError();
    }

    @Inject(method = "clearDisplayCacheAfterPageChange", at = @At("RETURN"))
    private void optigui_reforged$pageChanged(CallbackInfo ci) {
        InteractionHandler.tryUpdateBookProperties(currentPage + 1, getNumPages());
    }
}
