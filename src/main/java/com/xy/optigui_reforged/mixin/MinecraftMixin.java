package com.xy.optigui_reforged.mixin;

import com.xy.optigui_reforged.internal.TextureReplacer;
import com.xy.optigui_reforged.internal.interaction.InteractionHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Starts or ends the interaction whenever the open screen changes.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public LocalPlayer player;

    @Shadow
    public Screen screen;

    @Inject(method = "setScreen(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("TAIL"))
    private void optigui_reforged$setScreen(Screen newScreen, CallbackInfo ci) {
        if (player != null && player.level() != null && screen != null) {
            InteractionHandler.interact(player, player.level(), screen);
        }
        TextureReplacer.handleScreenChange(screen);
    }
}
