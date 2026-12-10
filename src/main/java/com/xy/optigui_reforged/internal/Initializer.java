package com.xy.optigui_reforged.internal;

import com.mojang.blaze3d.platform.InputConstants;
import com.xy.optigui_reforged.registry.FilterLoaderRegistry;
import com.xy.optigui_reforged.registry.RetexturableScreenRegistry;
import com.xy.optigui_reforged.resource.OptiFineFilterLoader;
import com.xy.optigui_reforged.resource.OptiGuiFilterLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import org.lwjgl.glfw.GLFW;

/**
 * Registers the built-in retexturable screens, the filter loaders, and the inspector key.
 */
public final class Initializer {
    private Initializer() {
    }

    /**
     * Copies the inspection of the open GUI to the clipboard. Registered by {@link com.xy.optigui_reforged.OptiGuiReforged}.
     */
    public static final KeyMapping INSPECTOR_KEY_BINDING = new KeyMapping(
            "key.optigui_reforged.inspect",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F12,
            "key.categories.optigui_reforged"
    );

    public static void initialize() {
        RetexturableScreenRegistry.register(AbstractContainerScreen.class);
        RetexturableScreenRegistry.register(BookViewScreen.class);
        RetexturableScreenRegistry.register(BookEditScreen.class);
        RetexturableScreenRegistry.register(HangingSignEditScreen.class);

        FilterLoaderRegistry.register(new OptiGuiFilterLoader());
        FilterLoaderRegistry.register(new OptiFineFilterLoader());
    }
}
