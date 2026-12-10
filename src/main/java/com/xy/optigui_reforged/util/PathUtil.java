package com.xy.optigui_reforged.util;

import net.minecraft.ResourceLocationException;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Resolves texture paths written in resource files relative to the file they appear in.
 */
public final class PathUtil {
    private PathUtil() {
    }

    /**
     * Resolves the absolute path of the given resource to resolve.
     *
     * @param pathToResolve The path to resolve
     * @param resource      The resource file to start resolving at
     * @return The found resource or {@code null}, if the path is malformed
     */
    public static ResourceLocation resolvePath(String pathToResolve, ResourceLocation resource) {
        return resolvePath(pathToResolve, resource, null);
    }

    /**
     * Resolves the absolute path of the given resource to resolve.
     *
     * @param pathToResolve The path to resolve
     * @param resource      The resource file to start resolving at
     * @param tildePath     The path {@code ~} represents, or {@code null} to disable this feature
     * @return The found resource or {@code null}, if the path is malformed
     */
    public static ResourceLocation resolvePath(String pathToResolve, ResourceLocation resource, String tildePath) {
        boolean tildeValid = tildePath != null && pathToResolve.startsWith("~/");
        String root = tildeValid ? tildePath + "/." : resource.getPath();
        String toResolve = tildeValid ? pathToResolve.substring(2) : pathToResolve;

        if (toResolve.startsWith("/")) return null;

        long colons = toResolve.chars().filter(c -> c == ':').count();
        if (colons == 0) {
            try {
                String path = normalize(resolveSibling(root, toResolve));

                if (path.contains("..")) return null;
                return new ResourceLocation(resource.getNamespace(), path);
            } catch (ResourceLocationException e) {
                return null;
            }
        } else if (colons == 1) {
            return ResourceLocation.tryParse(toResolve);
        }
        return null;
    }

    /**
     * Replaces the last segment of {@code root} with {@code other}, the way {@code Path.resolveSibling} does.
     */
    static String resolveSibling(String root, String other) {
        String trimmedRoot = stripTrailingSlashes(root);
        int lastSlash = trimmedRoot.lastIndexOf('/');
        if (lastSlash < 0) return other;
        return trimmedRoot.substring(0, lastSlash) + "/" + other;
    }

    /**
     * Removes empty and {@code .} segments and folds {@code name/..} pairs, the way {@code Path.normalize} does.
     * Leading {@code ..} segments are kept.
     */
    static String normalize(String path) {
        Deque<String> segments = new ArrayDeque<>();
        for (String segment : path.split("/")) {
            if (segment.isEmpty() || segment.equals(".")) continue;
            if (segment.equals("..") && !segments.isEmpty() && !segments.peekLast().equals("..")) {
                segments.removeLast();
            } else {
                segments.addLast(segment);
            }
        }
        return String.join("/", segments);
    }

    private static String stripTrailingSlashes(String s) {
        int end = s.length();
        while (end > 1 && s.charAt(end - 1) == '/') end--;
        return s.substring(0, end);
    }
}
