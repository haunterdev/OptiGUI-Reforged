package com.xy.optigui_reforged.interaction;

import net.minecraft.client.gui.screens.Screen;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Callback fired before an interaction begins.
 */
@FunctionalInterface
public interface IBeforeInteractionBeginCallback {
    /**
     * Called right before an interaction begins. This is the last place when calling {@link Interaction#prepare} is valid.
     *
     * @param screen The screen, which triggered the interaction and is about to be opened
     */
    void onBeforeBegin(Screen screen);

    /**
     * Listeners of the event fired before an interaction begins.
     */
    List<IBeforeInteractionBeginCallback> LISTENERS = new CopyOnWriteArrayList<>();

    /**
     * Registers a listener for the event fired before an interaction begins.
     */
    static void register(IBeforeInteractionBeginCallback listener) {
        LISTENERS.add(listener);
    }

    /**
     * Fires the event to every registered listener in registration order.
     */
    static void invoke(Screen screen) {
        for (IBeforeInteractionBeginCallback listener : LISTENERS) {
            listener.onBeforeBegin(screen);
        }
    }
}
