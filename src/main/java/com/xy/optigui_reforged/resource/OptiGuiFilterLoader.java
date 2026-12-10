package com.xy.optigui_reforged.resource;

import com.xy.optigui_reforged.internal.util.KeyValueFile;
import com.xy.optigui_reforged.internal.util.Util;
import com.xy.optigui_reforged.registry.ContainerDefaultGuiTextureRegistry;
import com.xy.optigui_reforged.util.Constants;
import com.xy.optigui_reforged.util.PathUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Custom GUI ini filter loader. Reads {@code assets/optigui/gui/**.ini} (existing OptiGUI packs) and
 * {@code assets/optigui_reforged/gui/**.ini}.
 */
public final class OptiGuiFilterLoader implements IFilterLoader {
    private static final List<String> NAMESPACES = Arrays.asList(Constants.INI_NAMESPACES);

    @Override
    public Collection<IRawFilterData> loadRawFilters(ResourceManager resourceManager, Logger logger) {
        Map<ResourceLocation, Resource> resources = resourceManager.listResources(
                Constants.OPTIGUI_RESOURCES_ROOT,
                id -> NAMESPACES.contains(id.getNamespace()) && id.getPath().endsWith(".ini")
        );

        List<IRawFilterData> result = new ArrayList<>();
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            ResourceLocation id = entry.getKey();
            Map<String, Map<String, String>> ini;
            try (InputStream stream = entry.getValue().open()) {
                ini = KeyValueFile.readIni(stream);
            } catch (IOException e) {
                logger.error("Failed to read `{}`", id, e);
                continue;
            }

            for (Map.Entry<String, Map<String, String>> sectionEntry : ini.entrySet()) {
                loadSection(id, sectionEntry.getKey(), new LinkedHashMap<>(sectionEntry.getValue()), logger, result);
            }
        }
        return result;
    }

    private static void loadSection(ResourceLocation id, String sectionName, Map<String, String> section, Logger logger,
                                    List<IRawFilterData> out) {
        List<String> split = Util.splitIgnoreEmpty(sectionName, ' ', '\t');
        if (split == null) return;

        List<ResourceLocation> containers = new ArrayList<>();
        for (String container : split) {
            if (container.startsWith("#")) continue;
            ResourceLocation containerId = ResourceLocation.tryParse(container);
            if (containerId == null) {
                logger.error("Invalid container identifier `{}` in `{}`", container, id);
                continue;
            }
            containers.add(containerId);
        }
        if (containers.isEmpty()) return;

        String rawReplacement = section.get("replacement");
        ResourceLocation replacement = rawReplacement == null ? null : PathUtil.resolvePath(rawReplacement, id);
        if (replacement == null) {
            logger.warn(
                    "Ignoring section [{}] in `{}`, because replacement texture `{}` cannot be resolved",
                    sectionName, id, rawReplacement
            );
            return;
        }

        section.remove("replacement");

        int priority = 0;
        if (section.containsKey("load.priority")) {
            String loadPriority = section.get("load.priority");
            try {
                priority = Integer.parseInt(loadPriority);
            } catch (NumberFormatException e) {
                logger.warn(
                        "Ignoring section [{}] in `{}`, because load priority `{}` is malformed",
                        sectionName, id, loadPriority
                );
                return;
            }
            section.remove("load.priority");
        }

        for (ResourceLocation container : containers) {
            out.add(new FilterData(priority, id, container, replacement, section));
        }
    }

    private record FilterData(
            int priority,
            ResourceLocation resource,
            ResourceLocation container,
            ResourceLocation replacementTexture,
            Map<String, String> section
    ) implements IRawFilterData {
        @Override
        public Set<ResourceLocation> replaceableTextures() {
            ResourceLocation texture = section.containsKey("interaction.texture")
                    ? ResourceLocation.tryParse(section.get("interaction.texture"))
                    : (container == null ? null : ContainerDefaultGuiTextureRegistry.get(container));
            return texture == null ? Set.of() : Set.of(texture);
        }

        @Override
        public Iterable<Map.Entry<String, String>> rawSelectorData() {
            return section.entrySet();
        }
    }
}
