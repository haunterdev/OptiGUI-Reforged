package com.xy.optigui_reforged.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * Registry ID lookups for blocks, entities, items and biomes.
 */
public final class RegistryUtil {
    private RegistryUtil() {
    }

    /**
     * Finds the ID of the given block in the registry.
     */
    public static ResourceLocation getId(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block);
    }

    /**
     * Finds the ID of the given entity's type in the registry.
     */
    public static ResourceLocation getId(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
    }

    /**
     * Finds the ID of the given item in the registry.
     */
    public static ResourceLocation getId(Item item) {
        return BuiltInRegistries.ITEM.getKey(item);
    }

    /**
     * Finds the biome ID at the given world position.
     *
     * @param pos The position to look up the biome
     */
    public static ResourceLocation getBiomeId(Level level, BlockPos pos) {
        return level.getBiome(pos).unwrapKey().map(ResourceKey::location)
                .orElseThrow(() -> new RuntimeException("Cannot load biome at " + pos + " in world " + level + "!"));
    }
}
