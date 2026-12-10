package com.xy.optigui_reforged.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.xy.optigui_reforged.internal.TextureReplacer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Swaps the texture bound for drawing while a retextured screen renders.
 */
@Mixin(value = RenderSystem.class, priority = 900)
public abstract class RenderSystemMixin {
    @ModifyVariable(
            method = "_setShaderTexture(ILnet/minecraft/resources/ResourceLocation;)V",
            at = @At("HEAD"),
            index = 1,
            argsOnly = true,
            remap = false
    )
    private static ResourceLocation optigui_reforged$setShaderTexture(ResourceLocation id) {
        return TextureReplacer.isReplacingTextures() && id != null ? TextureReplacer.replaceTexture(id) : id;
    }
}
