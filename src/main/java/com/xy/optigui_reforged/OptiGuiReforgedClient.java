package com.xy.optigui_reforged;

import com.xy.optigui_reforged.internal.FilterLoader;
import com.xy.optigui_reforged.internal.Initializer;
import com.xy.optigui_reforged.internal.TextureReplacer;
import com.xy.optigui_reforged.internal.interaction.InteractionHandler;
import com.xy.optigui_reforged.internal.selector.Selectors;
import com.xy.optigui_reforged.registry.ContainerDefaultGuiTextureRegistry;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * Client setup: the built-in screens, filter loaders, selectors and default textures are registered at mod
 * construction, so they are ready before the first resource reload reads the packs.
 */
final class OptiGuiReforgedClient {
    private OptiGuiReforgedClient() {
    }

    static void init(IEventBus modBus) {
        Initializer.initialize();
        Selectors.registerSelectors();
        Selectors.registerLoadSelectors();
        ContainerDefaultGuiTextureRegistry.load();
        InteractionHandler.initialize();

        modBus.addListener(OptiGuiReforgedClient::registerKeyMappings);
        modBus.addListener(OptiGuiReforgedClient::registerReloadListeners);

        MinecraftForge.EVENT_BUS.register(TextureReplacer.class);
        MinecraftForge.EVENT_BUS.register(InteractionHandler.class);
    }

    private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(Initializer.INSPECTOR_KEY_BINDING);
    }

    private static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(FilterLoader.INSTANCE);
    }
}
