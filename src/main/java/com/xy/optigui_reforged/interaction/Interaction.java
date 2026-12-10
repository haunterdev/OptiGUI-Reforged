package com.xy.optigui_reforged.interaction;

import com.xy.optigui_reforged.internal.TextureReplacer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.HitResult;

/**
 * Interaction representation with a block entity or entity.
 *
 * @param container The identifier of the interacted container. Same as in the {@code /summon} or {@code /setblock} commands
 * @param texture   The texture to be replaced
 * @param screen    The active GUI screen
 * @param data      The details of the interaction
 */
public record Interaction(ResourceLocation container, ResourceLocation texture, Screen screen, Data data) {
    /**
     * Details about an interaction.
     *
     * @param player      The interacting player
     * @param world       The world the interaction happened in. Must be client world
     * @param hand        The player's interacting hand
     * @param hitResult   The hit result of the interaction, if any
     * @param extra       Extra properties to supply to the filters. Can be mutable
     * @param blockEntity The target block entity. Is {@code null}, if {@code entity} is not {@code null}
     * @param entity      The target entity. Is {@code null}, if {@code blockEntity} is not {@code null}
     */
    public record Data(
            Player player,
            Level world,
            InteractionHand hand,
            HitResult hitResult,
            Object extra,
            BlockEntity blockEntity,
            Entity entity
    ) {
        public Data {
            if (!world.isClientSide) throw new IllegalArgumentException("World must be client world");
            if (blockEntity != null && entity != null)
                throw new IllegalArgumentException("Can't set both blockEntity and entity");
        }

        /**
         * Gets {@link #entity()} if not {@code null}, or the entity {@link #player()} is sitting on. Preferred over {@link #entity()}.
         */
        public Entity entityOrRiddenEntity() {
            return entity != null ? entity : player.getVehicle();
        }

        /**
         * A copy of this data with only the player, world and hand kept.
         */
        public Data withoutTarget() {
            return new Data(player, world, hand, null, null, null, null);
        }
    }

    private static boolean prepare(
            ResourceLocation container,
            Player player,
            Level world,
            InteractionHand hand,
            HitResult hitResult,
            Object extra,
            BlockEntity blockEntity,
            Entity entity
    ) {
        return TextureReplacer.prepareInteraction(
                container,
                new Data(player, world, hand, hitResult, extra, blockEntity, entity)
        );
    }

    /**
     * Prepares the texture replacer for an interaction. Must be called before a {@link Screen} is opened.
     * If called multiple times before a {@link Screen} is opened, the last call takes effect.
     *
     * @return {@code true} if a GUI is not open, otherwise {@code false}
     * @see Data
     * @see IBeforeInteractionBeginCallback
     */
    public static boolean prepare(
            ResourceLocation container,
            Player player,
            Level world,
            InteractionHand hand,
            HitResult hitResult,
            Object extra
    ) {
        return prepare(container, player, world, hand, hitResult, extra, null, null);
    }

    /**
     * Prepares the texture replacer for an interaction with a block entity. Must be called before a {@link Screen} is opened.
     * If called multiple times before a {@link Screen} is opened, the last call takes effect.
     *
     * @return {@code true} if a GUI is not open, otherwise {@code false}
     * @see Data
     * @see IBeforeInteractionBeginCallback
     */
    public static boolean prepare(
            ResourceLocation container,
            Player player,
            Level world,
            InteractionHand hand,
            HitResult hitResult,
            Object extra,
            BlockEntity blockEntity
    ) {
        return prepare(container, player, world, hand, hitResult, extra, blockEntity, null);
    }

    /**
     * Prepares the texture replacer for an interaction with an entity. Must be called before a {@link Screen} is opened.
     * If called multiple times before a {@link Screen} is opened, the last call takes effect.
     *
     * @return {@code true} if a GUI is not open, otherwise {@code false}
     * @see Data
     * @see IBeforeInteractionBeginCallback
     */
    public static boolean prepare(
            ResourceLocation container,
            Player player,
            Level world,
            InteractionHand hand,
            HitResult hitResult,
            Object extra,
            Entity entity
    ) {
        return prepare(container, player, world, hand, hitResult, extra, null, entity);
    }
}
