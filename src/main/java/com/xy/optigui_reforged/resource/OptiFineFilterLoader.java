package com.xy.optigui_reforged.resource;

import com.xy.optigui_reforged.internal.util.KeyValueFile;
import com.xy.optigui_reforged.internal.util.Util;
import com.xy.optigui_reforged.registry.ContainerDefaultGuiTextureRegistry;
import com.xy.optigui_reforged.util.Constants;
import com.xy.optigui_reforged.util.PathUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.DyeColor;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * OptiFine properties filter loader. Reads {@code assets/minecraft/optifine/gui/container/**.properties}.
 */
public final class OptiFineFilterLoader implements IFilterLoader {
    private static final Set<String> DISPENSER_VARIANTS = Set.of("dispenser", "dropper");
    private static final List<String> HORSE_VARIANTS = List.of("horse", "donkey", "mule", "llama");

    @Override
    public Collection<IRawFilterData> loadRawFilters(ResourceManager resourceManager, Logger logger) {
        Map<ResourceLocation, Resource> resources = resourceManager.listResources(
                Constants.OPTIFINE_RESOURCES_ROOT,
                id -> id.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE) && id.getPath().endsWith(".properties")
        );

        List<IRawFilterData> result = new ArrayList<>();
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            Map<String, String> properties;
            try (InputStream stream = entry.getValue().open()) {
                properties = KeyValueFile.readProperties(stream);
            } catch (IOException e) {
                logger.error("Failed to read `{}`", entry.getKey(), e);
                continue;
            }
            createFilterData(resourceManager, entry.getKey(), properties, logger, result);
        }
        return result;
    }

    private static void createFilterData(
            ResourceManager resourceManager,
            ResourceLocation resourcePath,
            Map<String, String> properties,
            Logger logger,
            List<IRawFilterData> out
    ) {
        if ("true".equals(properties.get("optigui.ignore"))) return;

        String container = properties.get("container");
        if (container == null) return;
        String texture = properties.get("texture");

        record TextureWithPath(String key, ResourceLocation original, String replacement) {
        }
        List<TextureWithPath> texturesWithPath = new ArrayList<>();
        for (Map.Entry<String, String> property : properties.entrySet()) {
            String key = property.getKey();
            if (!key.startsWith("texture.")) continue;

            String partialPath = key.substring("texture.".length());
            String fullPath = "textures/gui/" + partialPath;
            if (!fullPath.endsWith(".png")) fullPath += ".png";
            ResourceLocation original = ResourceLocation.tryParse(fullPath);
            if (original == null) continue;
            texturesWithPath.add(new TextureWithPath(key, original, property.getValue()));
        }

        if (texture != null) {
            ResourceLocation resolvedReplacement = resolveTexture(resourceManager, texture, resourcePath);
            if (resolvedReplacement != null) {
                createFilterData(resourcePath, container, resolvedReplacement, properties, out);
            } else {
                logger.warn(
                        "Ignoring container `{}` in `{}`, because replacement texture `{}` cannot be resolved",
                        container, resourcePath, texture
                );
            }
        }

        for (TextureWithPath textureWithPath : texturesWithPath) {
            ResourceLocation resolvedReplacement = resolveTexture(resourceManager, textureWithPath.replacement(), resourcePath);
            if (resolvedReplacement == null) {
                logger.warn(
                        "Ignoring `{}` in `{}`, because replacement texture `{}` cannot be resolved",
                        textureWithPath.key(), resourcePath, textureWithPath.replacement()
                );
                continue;
            }
            out.add(new TexturePathFilterData(resourcePath, textureWithPath.original(), resolvedReplacement, properties));
        }
    }

    private static void createFilterData(
            ResourceLocation resource,
            String container,
            ResourceLocation replacementTexture,
            Map<String, String> properties,
            List<IRawFilterData> out
    ) {
        switch (container) {
            case "anvil" -> {
                out.add(new OptiFineFilterData(resource, "anvil", replacementTexture, properties, false));
                out.add(new OptiFineFilterData(resource, "chipped_anvil", replacementTexture, properties, false));
                out.add(new OptiFineFilterData(resource, "damaged_anvil", replacementTexture, properties, false));
            }
            case "beacon" -> out.add(new BeaconFilterData(resource, replacementTexture, properties));
            case "brewing_stand" -> out.add(new OptiFineFilterData(resource, "brewing_stand", replacementTexture, properties, true));
            case "chest" -> {
                Boolean large = Util.toBoolean(properties.get("large"));
                Boolean trapped = Util.toBoolean(properties.get("trapped"));
                Boolean ender = Util.toBoolean(properties.get("ender"));

                if (ender != Boolean.TRUE) {
                    if (trapped != Boolean.TRUE) {
                        out.add(new ChestFilterData(resource, "chest", replacementTexture, properties));
                    }
                    if (trapped != Boolean.FALSE) {
                        out.add(new ChestFilterData(resource, "trapped_chest", replacementTexture, properties));
                    }
                }
                // Ender chests can't be large, trapped, and can't be named
                String name = properties.get("name");
                if (ender != Boolean.FALSE && large != Boolean.TRUE && trapped != Boolean.TRUE && (name == null || name.isEmpty())) {
                    out.add(new OptiFineFilterData(resource, "ender_chest", replacementTexture, properties, false));
                }
            }
            case "crafting" -> out.add(new OptiFineFilterData(resource, "crafting_table", replacementTexture, properties, false));
            case "dispenser" -> {
                List<String> variants = splitToSet(properties.get("variants"));
                if (variants != null) variants.removeIf(variant -> !DISPENSER_VARIANTS.contains(variant));
                else variants = List.of("dispenser");
                for (String variant : variants) {
                    out.add(new OptiFineFilterData(resource, variant, replacementTexture, properties, true));
                }
            }
            case "enchantment" -> out.add(new OptiFineFilterData(resource, "enchanting_table", replacementTexture, properties, true));
            case "furnace" -> out.add(new OptiFineFilterData(resource, "furnace", replacementTexture, properties, true));
            case "hopper" -> out.add(new OptiFineFilterData(resource, "hopper", replacementTexture, properties, true));
            case "horse" -> {
                List<String> split = splitOrNull(properties.get("variants"));
                Set<String> entities = new LinkedHashSet<>();
                if (split != null) {
                    for (String entity : split) {
                        if (HORSE_VARIANTS.contains(entity)) entities.add(entity);
                    }
                } else {
                    entities.addAll(HORSE_VARIANTS);
                }
                if (entities.remove("llama")) {
                    out.add(new LlamaFilterData(resource, replacementTexture, properties));
                }
                for (String entity : entities) {
                    out.add(new OptiFineFilterData(resource, entity, replacementTexture, properties, true));
                }
            }
            case "villager" -> out.add(new VillagerFilterData(resource, replacementTexture, properties));
            case "shulker_box" -> {
                List<String> colors = splitToSet(properties.get("colors"));
                List<String> shulkerBoxes = new ArrayList<>();
                if (colors != null) {
                    for (String color : colors) {
                        if (DyeColor.byName(color, null) != null) shulkerBoxes.add(color + "_shulker_box");
                    }
                } else {
                    shulkerBoxes.add("shulker_box");
                }
                for (String shulkerBox : shulkerBoxes) {
                    out.add(new OptiFineFilterData(resource, shulkerBox, replacementTexture, properties, true));
                }
            }
            case "creative" -> {
            }
            case "inventory" -> out.add(new PlayerFilterData(resource, replacementTexture, properties));
            default -> {
            }
        }
    }

    private static List<String> splitOrNull(String value) {
        return value == null ? null : Util.splitIgnoreEmpty(value, ' ', '\t');
    }

    /**
     * Splits at blanks and removes duplicates, keeping the first occurrence order.
     */
    private static List<String> splitToSet(String value) {
        List<String> split = splitOrNull(value);
        return split == null ? null : new ArrayList<>(new LinkedHashSet<>(split));
    }

    private static ResourceLocation resolveTexture(ResourceManager resourceManager, String texture, ResourceLocation resourcePath) {
        ResourceLocation texturePath = PathUtil.resolvePath(texture, resourcePath, Constants.OPTIFINE_TILDE_PATH);
        if (texturePath == null) return null;

        if (resourceManager.getResource(texturePath).isPresent()) return texturePath;

        ResourceLocation withExtension;
        try {
            withExtension = new ResourceLocation(texturePath.getNamespace(), texturePath.getPath() + ".png");
        } catch (RuntimeException e) {
            return null;
        }

        return resourceManager.getResource(withExtension).isPresent() ? withExtension : null;
    }

    private static Map.Entry<String, String> pair(String key, String value) {
        return new SimpleEntry<>(key, value);
    }

    private static Map.Entry<String, String> getNameSelectorData(String name) {
        if (name.startsWith("pattern:")) return pair("name.wildcard", name.substring("pattern:".length()));
        if (name.startsWith("ipattern:")) return pair("name.wildcard.ignore_case", name.substring("ipattern:".length()));
        if (name.startsWith("regex:")) return pair("name.regex", name.substring("regex:".length()));
        if (name.startsWith("iregex:")) return pair("name.regex.ignore_case", name.substring("iregex:".length()));
        return pair("name", name);
    }

    private static class OptiFineFilterData implements IRawFilterData {
        private final ResourceLocation resource;
        private final ResourceLocation container;
        private final ResourceLocation replacementTexture;
        protected final Map<String, String> properties;
        private final boolean filterName;
        protected Set<ResourceLocation> replaceableTextures;

        OptiFineFilterData(ResourceLocation resource, ResourceLocation container, ResourceLocation replacementTexture,
                           Map<String, String> properties, boolean filterName) {
            this.resource = resource;
            this.container = container;
            this.replacementTexture = replacementTexture;
            this.properties = properties;
            this.filterName = filterName;

            ResourceLocation defaultTexture = container == null ? null : ContainerDefaultGuiTextureRegistry.get(container);
            this.replaceableTextures = defaultTexture == null ? Set.of() : Set.of(defaultTexture);
        }

        OptiFineFilterData(ResourceLocation resource, String container, ResourceLocation replacementTexture,
                           Map<String, String> properties, boolean filterName) {
            this(resource, new ResourceLocation(container), replacementTexture, properties, filterName);
        }

        ResourceLocation originalTexture() {
            return container == null ? null : ContainerDefaultGuiTextureRegistry.get(container);
        }

        @Override
        public ResourceLocation resource() {
            return resource;
        }

        @Override
        public ResourceLocation container() {
            return container;
        }

        @Override
        public Set<ResourceLocation> replaceableTextures() {
            return replaceableTextures;
        }

        @Override
        public ResourceLocation replacementTexture() {
            return replacementTexture;
        }

        @Override
        public Iterable<Map.Entry<String, String>> rawSelectorData() {
            List<Map.Entry<String, String>> data = new ArrayList<>();
            ResourceLocation original = originalTexture();
            if (original != null) data.add(pair("interaction.texture", original.toString()));
            addIfPresent(data, "biomes", "biomes");
            addIfPresent(data, "heights", "heights");
            if (filterName) {
                String name = properties.get("name");
                if (name != null) data.add(getNameSelectorData(name));
            }
            return data;
        }

        protected void addIfPresent(List<Map.Entry<String, String>> data, String property, String selector) {
            String value = properties.get(property);
            if (value != null) data.add(pair(selector, value));
        }
    }

    private static final class BeaconFilterData extends OptiFineFilterData {
        BeaconFilterData(ResourceLocation resource, ResourceLocation replacementTexture, Map<String, String> properties) {
            super(resource, "beacon", replacementTexture, properties, true);
        }

        @Override
        public Iterable<Map.Entry<String, String>> rawSelectorData() {
            List<Map.Entry<String, String>> data = (List<Map.Entry<String, String>>) super.rawSelectorData();
            addIfPresent(data, "levels", "beacon.levels");
            return data;
        }
    }

    private static final class ChestFilterData extends OptiFineFilterData {
        ChestFilterData(ResourceLocation resource, String container, ResourceLocation replacementTexture,
                        Map<String, String> properties) {
            super(resource, container, replacementTexture, properties, true);
        }

        @Override
        public Iterable<Map.Entry<String, String>> rawSelectorData() {
            List<Map.Entry<String, String>> data = (List<Map.Entry<String, String>>) super.rawSelectorData();
            addIfPresent(data, "large", "chest.large");
            String christmas = properties.get("christmas");
            if (christmas != null) {
                Boolean isChristmas = Util.toBoolean(christmas);
                if (isChristmas == Boolean.TRUE) data.add(pair("date", "dec@24-26"));
                else if (isChristmas == Boolean.FALSE) data.add(pair("date", "1 2 3 4 5 6 7 8 9 spooktober 11 dec@1-23 dec@27-31"));
            }
            return data;
        }
    }

    private static final class LlamaFilterData extends OptiFineFilterData {
        LlamaFilterData(ResourceLocation resource, ResourceLocation replacementTexture, Map<String, String> properties) {
            super(resource, "llama", replacementTexture, properties, true);
        }

        @Override
        public Iterable<Map.Entry<String, String>> rawSelectorData() {
            List<Map.Entry<String, String>> data = (List<Map.Entry<String, String>>) super.rawSelectorData();
            addIfPresent(data, "colors", "llama.colors");
            return data;
        }
    }

    private static final class VillagerFilterData extends OptiFineFilterData {
        VillagerFilterData(ResourceLocation resource, ResourceLocation replacementTexture, Map<String, String> properties) {
            super(resource, "villager", replacementTexture, properties, true);
        }

        @Override
        public Iterable<Map.Entry<String, String>> rawSelectorData() {
            List<Map.Entry<String, String>> data = (List<Map.Entry<String, String>>) super.rawSelectorData();
            Set<String> professions = professionSelectors();
            if (!professions.isEmpty()) data.add(pair("villager.professions", String.join(" ", professions)));
            return data;
        }

        private Set<String> professionSelectors() {
            Set<String> result = new LinkedHashSet<>();
            List<String> professions = splitOrNull(properties.get("professions"));
            if (professions == null) return result;

            for (String profession : professions) {
                String[] parts = profession.split(":", -1);
                if (parts.length == 1) {
                    result.add(parts[0]);
                } else if (parts.length == 2) {
                    List<String> levels = Util.splitIgnoreEmpty(parts[1], ',');
                    if (levels == null) continue;
                    for (String level : levels) result.add(parts[0] + "@" + level);
                }
            }
            return result;
        }
    }

    private static final class PlayerFilterData extends OptiFineFilterData {
        PlayerFilterData(ResourceLocation resource, ResourceLocation replacementTexture, Map<String, String> properties) {
            super(resource, "player", replacementTexture, properties, false);
        }

        @Override
        public Iterable<Map.Entry<String, String>> rawSelectorData() {
            List<Map.Entry<String, String>> data = new ArrayList<>();
            ResourceLocation original = originalTexture();
            if (original != null) data.add(pair("interaction.texture", original.toString()));
            addIfPresent(data, "biomes", "player.biomes");
            addIfPresent(data, "heights", "player.heights");
            return data;
        }
    }

    private static final class TexturePathFilterData extends OptiFineFilterData {
        private final ResourceLocation originalTexture;

        TexturePathFilterData(ResourceLocation resource, ResourceLocation originalTexture, ResourceLocation replacementTexture,
                              Map<String, String> properties) {
            super(resource, (ResourceLocation) null, replacementTexture, properties, false);
            this.originalTexture = originalTexture;
            this.replaceableTextures = Set.of(originalTexture);
        }

        @Override
        ResourceLocation originalTexture() {
            return originalTexture;
        }

        @Override
        public Iterable<Map.Entry<String, String>> rawSelectorData() {
            List<Map.Entry<String, String>> data = new ArrayList<>();
            data.add(pair("interaction.texture", originalTexture.toString()));
            addIfPresent(data, "biomes", "player.biomes");
            addIfPresent(data, "heights", "player.heights");
            return data;
        }
    }
}
