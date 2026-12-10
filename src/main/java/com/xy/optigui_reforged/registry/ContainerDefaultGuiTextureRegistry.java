package com.xy.optigui_reforged.registry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModFileInfo;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Default GUI textures of Minecraft and modded containers.
 * <p>
 * To register your mod's containers' default GUI textures, ship a file named
 * {@value #CONTAINER_DEFAULT_TEXTURES_PATH} in your mod jar. It must be a JSON object: the keys are the container IDs
 * (block, entity or item IDs), and the values are the default GUI textures.
 */
public final class ContainerDefaultGuiTextureRegistry {
    public static final String CONTAINER_DEFAULT_TEXTURES_PATH = "META-INF/optigui_reforged/container_default_gui_textures.json";

    private static final Map<ResourceLocation, ResourceLocation> CONTAINER_TEXTURES = new HashMap<>();

    private ContainerDefaultGuiTextureRegistry() {
    }

    /**
     * Reads the default GUI textures of every loaded mod file.
     */
    public static void load() {
        CONTAINER_TEXTURES.clear();
        for (IModFileInfo modFile : ModList.get().getModFiles()) {
            String modId = modFile.getMods().isEmpty() ? modFile.getFile().getFileName() : modFile.getMods().get(0).getModId();
            try {
                loadModTextures(modFile);
            } catch (Exception e) {
                throw new RuntimeException("Failed to load container default GUI textures from mod `" + modId + "`", e);
            }
        }
    }

    private static void loadModTextures(IModFileInfo modFile) throws Exception {
        Path path = modFile.getFile().findResource(CONTAINER_DEFAULT_TEXTURES_PATH.split("/"));
        if (path == null || !Files.isRegularFile(path)) return;

        JsonObject texturesObj;
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            texturesObj = JsonParser.parseReader(reader).getAsJsonObject();
        }

        for (Map.Entry<String, JsonElement> entry : texturesObj.entrySet()) {
            String key = entry.getKey();
            String valueString = entry.getValue().getAsString();

            ResourceLocation keyId = new ResourceLocation(key);
            ResourceLocation valueId = new ResourceLocation(valueString);

            if (CONTAINER_TEXTURES.containsKey(keyId)) {
                throw new RuntimeException("A default GUI texture for container `" + key + "` has already been registered");
            }

            CONTAINER_TEXTURES.put(keyId, valueId);
        }
    }

    /**
     * Checks if the default GUI texture of a container is known.
     *
     * @param container The id of the entity or block entity
     */
    public static boolean contains(ResourceLocation container) {
        return CONTAINER_TEXTURES.containsKey(container);
    }

    /**
     * Gets the default GUI texture of the given container, or {@code null}, if it's unknown.
     *
     * @param container The id of the entity or block entity to get its GUI texture
     */
    public static ResourceLocation get(ResourceLocation container) {
        return CONTAINER_TEXTURES.get(container);
    }
}
