package com.xy.optigui_reforged.internal.selector;

import com.xy.optigui_reforged.internal.util.Util;
import com.xy.optigui_reforged.selector.ILoadSelector;
import net.minecraftforge.fml.ModList;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Load selectors: {@code if} (a boolean) and {@code if.mods} (a list of mod IDs with optional version predicates).
 */
public final class LoadSelectors {
    private LoadSelectors() {
    }

    public static final class ConditionalLoadSelector implements ILoadSelector {
        @Override
        public boolean test(String selectorValue) {
            return Util.toBooleanStrict(selectorValue);
        }
    }

    /**
     * Each element is {@code modid} or {@code modid<op><version>}, with the operators {@code >= <= > < = ~ ^}. A
     * version may end in {@code x} as a wildcard (only with {@code =}). All mods must be loaded and match.
     */
    public static final class ModsLoadSelector implements ILoadSelector {
        private static final String[] OPERATORS = {">=", "<=", ">", "<", "=", "~", "^"};

        @Override
        public boolean test(String selectorValue) {
            List<String> parts = Util.splitIgnoreEmpty(selectorValue, ' ', '\t');
            if (parts == null) return false;

            List<Map.Entry<String, Predicate<ArtifactVersion>>> predicates = Util.mapNotNull(parts, ModsLoadSelector::parseVersion, failed -> {
                throw new RuntimeException("Invalid mod predicates: " + Util.joinNotFound(failed));
            });
            if (predicates.isEmpty()) return false;

            boolean all = true;
            for (Map.Entry<String, Predicate<ArtifactVersion>> predicate : predicates) {
                Boolean matches = ModList.get().getModContainerById(predicate.getKey())
                        .map(container -> predicate.getValue().test(container.getModInfo().getVersion()))
                        .orElse(false);
                all &= matches;
            }
            return all;
        }

        private static Map.Entry<String, Predicate<ArtifactVersion>> parseVersion(String modWithVersion) {
            try {
                int versionIndex = -1;
                for (int i = 0; i < modWithVersion.length() && versionIndex < 0; i++) {
                    for (String operator : OPERATORS) {
                        if (modWithVersion.startsWith(operator, i)) {
                            versionIndex = i;
                            break;
                        }
                    }
                }
                if (versionIndex < 0) return Map.entry(modWithVersion, version -> true);

                String modId = modWithVersion.substring(0, versionIndex);
                String modVersion = modWithVersion.substring(versionIndex);
                if (modVersion.isEmpty()) return Map.entry(modId, version -> true);

                return Map.entry(modId, parsePredicate(modVersion));
            } catch (Exception e) {
                return null;
            }
        }

        private static Predicate<ArtifactVersion> parsePredicate(String predicate) {
            String operator = null;
            for (String candidate : OPERATORS) {
                if (predicate.startsWith(candidate)) {
                    operator = candidate;
                    break;
                }
            }
            if (operator == null) throw new IllegalArgumentException(predicate);

            String version = predicate.substring(operator.length());
            if (version.isEmpty()) throw new IllegalArgumentException(predicate);

            if (version.endsWith(".x") || version.endsWith(".X") || version.equals("x") || version.equals("X")) {
                if (!operator.equals("=")) throw new IllegalArgumentException(predicate);
                int[] prefix = numericPrefix(version.substring(0, Math.max(0, version.length() - 2)));
                return actual -> startsWith(actual, prefix);
            }

            DefaultArtifactVersion target = new DefaultArtifactVersion(version);
            return switch (operator) {
                case ">=" -> actual -> compare(actual, target) >= 0;
                case "<=" -> actual -> compare(actual, target) <= 0;
                case ">" -> actual -> compare(actual, target) > 0;
                case "<" -> actual -> compare(actual, target) < 0;
                case "=" -> actual -> compare(actual, target) == 0;
                case "~" -> {
                    DefaultArtifactVersion upper = new DefaultArtifactVersion(target.getMajorVersion() + "." + (target.getMinorVersion() + 1));
                    yield actual -> compare(actual, target) >= 0 && compare(actual, upper) < 0;
                }
                case "^" -> {
                    DefaultArtifactVersion upper = new DefaultArtifactVersion(String.valueOf(target.getMajorVersion() + 1));
                    yield actual -> compare(actual, target) >= 0 && compare(actual, upper) < 0;
                }
                default -> throw new IllegalArgumentException(predicate);
            };
        }

        private static int compare(ArtifactVersion actual, ArtifactVersion target) {
            return new DefaultArtifactVersion(actual.toString()).compareTo(target);
        }

        private static int[] numericPrefix(String version) {
            if (version.isEmpty()) return new int[0];
            String[] parts = version.split("\\.");
            int[] numbers = new int[parts.length];
            for (int i = 0; i < parts.length; i++) numbers[i] = Integer.parseInt(parts[i]);
            return numbers;
        }

        private static boolean startsWith(ArtifactVersion actual, int[] prefix) {
            int[] components = {actual.getMajorVersion(), actual.getMinorVersion(), actual.getIncrementalVersion()};
            if (prefix.length > components.length) return false;
            for (int i = 0; i < prefix.length; i++) {
                if (components[i] != prefix[i]) return false;
            }
            return true;
        }
    }
}
