package com.xy.optigui_reforged.internal;

import com.xy.optigui_reforged.interaction.IBeforeInteractionBeginCallback;
import com.xy.optigui_reforged.interaction.Interaction;
import com.xy.optigui_reforged.internal.filter.ContainerMapFilter;
import com.xy.optigui_reforged.registry.ContainerDefaultGuiTextureRegistry;
import com.xy.optigui_reforged.registry.RetexturableScreenRegistry;
import com.xy.optigui_reforged.util.RegistryUtil;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Holds the current interaction and swaps GUI textures for the replacement the loaded filters pick.
 * Registered on the Forge event bus by {@link com.xy.optigui_reforged.OptiGuiReforged}.
 */
public final class TextureReplacer {
    private TextureReplacer() {
    }

    private static final class InteractionHolder {
        private static final Map<ResourceLocation, ResourceLocation> REPLACEMENT_CACHE = new HashMap<>();

        private static boolean interacting = false;
        private static ResourceLocation container = null;
        private static Interaction.Data data = null;
        private static Screen screen = null;

        static boolean prepare(ResourceLocation newContainer, Interaction.Data newData) {
            if (interacting) return false;

            container = newContainer;
            data = newData;
            return true;
        }

        static void begin(Screen newScreen) {
            IBeforeInteractionBeginCallback.invoke(newScreen);

            screen = newScreen;
            interacting = true;
        }

        static void end() {
            container = null;
            data = data == null ? null : data.withoutTarget();
            interacting = false;

            REPLACEMENT_CACHE.clear();
        }

        static Interaction createInteraction(ResourceLocation texture) {
            if (!interacting) return null;

            ResourceLocation interactionContainer = container;
            if (interactionContainer == null) {
                Player player = data == null ? null : data.player();
                Entity vehicle = player == null ? null : player.getVehicle();
                interactionContainer = vehicle == null ? null : RegistryUtil.getId(vehicle);
            }
            if (interactionContainer == null || data == null) return null;

            return new Interaction(interactionContainer, texture, screen, data);
        }
    }

    private static ContainerMapFilter filter = new ContainerMapFilter(new HashMap<>());
    private static Set<ResourceLocation> replaceableTextures = Set.of();
    private static boolean replacingTextures = false;

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.side != LogicalSide.CLIENT || event.phase != TickEvent.Phase.END) return;
        if (InteractionHolder.interacting) {
            InteractionHolder.REPLACEMENT_CACHE.clear();
        }
    }

    @SubscribeEvent
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        LocalPlayer player = event.getPlayer();
        InteractionHolder.data = new Interaction.Data(player, player.level(), InteractionHand.MAIN_HAND, null, null, null, null);
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        InteractionHolder.end();
        InteractionHolder.data = null;
    }

    /**
     * Keeps the interaction data on the new player object after respawning or changing dimensions.
     */
    @SubscribeEvent
    public static void onPlayerClone(ClientPlayerNetworkEvent.Clone event) {
        LocalPlayer player = event.getNewPlayer();
        InteractionHolder.data = new Interaction.Data(player, player.level(), InteractionHand.MAIN_HAND, null, null, null, null);
    }

    /**
     * The interaction the inspector describes: the current one, with the container's default texture.
     */
    public static Interaction getInspectableInteraction() {
        ResourceLocation container = InteractionHolder.container;
        if (container == null) return null;
        ResourceLocation texture = ContainerDefaultGuiTextureRegistry.get(container);
        if (texture == null) return null;
        return InteractionHolder.createInteraction(texture);
    }

    public static Interaction.Data getInteractionData() {
        return InteractionHolder.data;
    }

    public static boolean isReplacingTextures() {
        return replacingTextures && InteractionHolder.interacting;
    }

    public static void setReplacingTextures(boolean value) {
        replacingTextures = value;
    }

    /**
     * Returns the replacement for {@code texture}, or {@code texture} itself when no filter replaces it.
     */
    public static ResourceLocation replaceTexture(ResourceLocation texture) {
        if (!replaceableTextures.contains(texture)) return texture;

        Interaction interaction = InteractionHolder.createInteraction(texture);
        if (interaction == null) return texture;

        return InteractionHolder.REPLACEMENT_CACHE.computeIfAbsent(
                texture,
                t -> Objects.requireNonNullElse(filter.evaluate(interaction), t)
        );
    }

    /**
     * Starts or ends the interaction when the open screen changes.
     */
    public static void handleScreenChange(Screen screen) {
        if (screen == null) InteractionHolder.end();
        else if (RetexturableScreenRegistry.contains(screen)) InteractionHolder.begin(screen);
        else InteractionHolder.end();
    }

    public static boolean prepareInteraction(ResourceLocation container, Interaction.Data data) {
        return InteractionHolder.prepare(container, data);
    }

    static void onFiltersLoaded(ContainerMapFilter newFilter, Set<ResourceLocation> newReplaceableTextures) {
        filter = newFilter;
        replaceableTextures = newReplaceableTextures;
        InteractionHolder.REPLACEMENT_CACHE.clear();
    }

    public static void clearReplacementCache() {
        InteractionHolder.REPLACEMENT_CACHE.clear();
    }
}
