package com.xy.optigui_reforged.mixin;

import com.xy.optigui_reforged.internal.Initializer;
import com.xy.optigui_reforged.registry.RetexturableScreenRegistry;
import com.xy.optigui_reforged.toast.InspectorToast;
import com.xy.optigui_reforged.util.InteractionUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Copies the inspection of the open retexturable screen to the clipboard when the inspector key is pressed.
 */
@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Shadow
    protected Minecraft minecraft;

    @Inject(method = "keyPressed(III)Z", at = @At("TAIL"))
    private void optigui_reforged$keyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (!RetexturableScreenRegistry.contains((Screen) (Object) this)) return;
        if (!Initializer.INSPECTOR_KEY_BINDING.matches(keyCode, scanCode)) return;

        String inspection = InteractionUtil.inspectInteraction();
        if (inspection == null) return;

        minecraft.keyboardHandler.setClipboard(inspection);
        minecraft.getToasts().addToast(new InspectorToast());
    }
}
