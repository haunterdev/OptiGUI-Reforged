package com.xy.optigui_reforged.registry;

import net.minecraft.client.gui.screens.Screen;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Registry holding screens, which can be retextured.
 */
public final class RetexturableScreenRegistry {
    private static final Set<Class<? extends Screen>> RETEXTURABLE_SCREENS = new LinkedHashSet<>();

    private RetexturableScreenRegistry() {
    }

    /**
     * Registers a screen and all of its subclasses as retexturable.
     *
     * @param screenClass The class of the screen
     */
    public static void register(Class<? extends Screen> screenClass) {
        RETEXTURABLE_SCREENS.add(screenClass);
    }

    /**
     * Checks if a given screen is registered as retexturable.
     *
     * @param screen The screen instance to check
     */
    public static boolean contains(Screen screen) {
        for (Class<? extends Screen> screenClass : RETEXTURABLE_SCREENS) {
            if (screenClass.isAssignableFrom(screen.getClass())) return true;
        }
        return false;
    }
}
