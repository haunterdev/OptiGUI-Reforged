package com.xy.optigui_reforged.toast;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;

/**
 * The toast shown after the inspector copied the current GUI's properties to the clipboard.
 */
public class InspectorToast implements Toast {
    private static final Component TITLE = Component.translatable("optigui_reforged.toast.inspector.title");
    private static final Component DESCRIPTION = Component.translatable("optigui_reforged.toast.inspector.description");

    @Override
    public Visibility render(GuiGraphics graphics, ToastComponent manager, long startTime) {
        Font font = manager.getMinecraft().font;
        graphics.blit(TEXTURE, 0, 0, 0, 0, width(), height());

        graphics.drawString(font, TITLE, 7, 7, 0xFF00FFFF, false);
        graphics.drawString(font, DESCRIPTION, 7, 18, 0xFFFFFFFF, false);
        return startTime >= 4000 * manager.getNotificationDisplayTimeMultiplier() ? Visibility.HIDE : Visibility.SHOW;
    }
}
