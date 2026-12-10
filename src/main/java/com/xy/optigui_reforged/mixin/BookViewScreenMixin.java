package com.xy.optigui_reforged.mixin;

import com.xy.optigui_reforged.internal.interaction.InteractionHandler;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Updates the book page properties of the current interaction after a written book (or lectern) changes page.
 */
@Mixin(BookViewScreen.class)
public abstract class BookViewScreenMixin {
    @Shadow
    private int currentPage;

    @Shadow
    private int getNumPages() {
        throw new AssertionError();
    }

    @Inject(method = "setPage(I)Z", at = @At("RETURN"))
    private void optigui_reforged$setPage(int index, CallbackInfoReturnable<Boolean> cir) {
        updateBookProperties();
    }

    @Inject(method = "pageForward", at = @At("RETURN"))
    private void optigui_reforged$pageForward(CallbackInfo ci) {
        updateBookProperties();
    }

    @Inject(method = "pageBack", at = @At("RETURN"))
    private void optigui_reforged$pageBack(CallbackInfo ci) {
        updateBookProperties();
    }

    private void updateBookProperties() {
        InteractionHandler.tryUpdateBookProperties(currentPage + 1, getNumPages());
    }
}
