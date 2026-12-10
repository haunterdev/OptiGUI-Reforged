package com.xy.optigui_reforged.util;

/**
 * Mod-wide constants: ids, resource roots and log keys.
 */
public final class Constants {
    private Constants() {
    }

    /**
     * Mod ID.
     */
    public static final String MOD_ID = "optigui_reforged";

    /**
     * Display name, used in logger names and the inspector output.
     */
    public static final String MOD_NAME = "OptiGUI Reforged";

    /**
     * Resource namespaces scanned for custom GUI ini resources: the OptiGUI pack namespace and this mod's own.
     */
    public static final String[] INI_NAMESPACES = {"optigui", MOD_ID};

    /**
     * Root folder to look for custom GUI ini resources.
     */
    public static final String OPTIGUI_RESOURCES_ROOT = "gui";

    /**
     * Root folder to look for OptiFine custom GUI properties.
     */
    public static final String OPTIFINE_RESOURCES_ROOT = "optifine/gui/container";

    /**
     * The resource path {@code ~} points to in OptiFine. The trailing dot is a dummy segment for sibling resolution.
     */
    public static final String OPTIFINE_TILDE_PATH = "optifine/.";

    /**
     * Log key naming the resource being loaded.
     */
    public static final String LOG_KEY_RESOURCE = "resource";

    /**
     * Log key naming the container being loaded from a resource.
     */
    public static final String LOG_KEY_CONTAINER = "container";
}
