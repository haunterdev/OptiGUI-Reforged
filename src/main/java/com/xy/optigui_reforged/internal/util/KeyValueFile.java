package com.xy.optigui_reforged.internal.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tolerant readers for the two text formats resource packs use: OptiFine {@code .properties} files and
 * {@code .ini} files with {@code [section]} headers.
 * <p>
 * Both share these rules: the key and value are split at the first {@code =} or {@code :} and trimmed, a line ending
 * in an odd number of backslashes continues on the next line, the last value of a repeated key wins, and malformed
 * lines are skipped instead of failing the whole file.
 */
public final class KeyValueFile {
    private KeyValueFile() {
    }

    /**
     * Reads a {@code .properties} file. Lines starting with {@code #} or {@code !} are comments.
     */
    public static Map<String, String> readProperties(InputStream stream) throws IOException {
        Map<String, String> result = new LinkedHashMap<>();
        for (String line : logicalLines(stream, "#!")) {
            putOption(result, line);
        }
        return result;
    }

    /**
     * Reads an {@code .ini} file into its sections, in file order. Lines starting with {@code ;} or {@code #} are
     * comments. Sections with the same name merge, and options before the first section are ignored.
     */
    public static Map<String, Map<String, String>> readIni(InputStream stream) throws IOException {
        Map<String, Map<String, String>> sections = new LinkedHashMap<>();
        Map<String, String> current = null;

        for (String line : logicalLines(stream, ";#")) {
            if (line.startsWith("[")) {
                int close = line.lastIndexOf(']');
                if (close <= 0) continue;
                String name = line.substring(1, close).trim();
                current = sections.computeIfAbsent(name, k -> new LinkedHashMap<>());
                continue;
            }
            if (current == null) continue;
            putOption(current, line);
        }
        return sections;
    }

    private static void putOption(Map<String, String> target, String line) {
        int separator = indexOfSeparator(line);
        if (separator <= 0) return;

        String key = unescape(line.substring(0, separator).trim());
        String value = unescape(line.substring(separator + 1).trim());
        if (key.isEmpty()) return;
        target.put(key, value);
    }

    private static int indexOfSeparator(String line) {
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\') {
                i++;
                continue;
            }
            if (c == '=' || c == ':') return i;
        }
        return -1;
    }

    /**
     * Joins continued lines and strips comments and blank lines. Each returned line is trimmed.
     */
    private static List<String> logicalLines(InputStream stream, String commentChars) throws IOException {
        List<String> lines = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        StringBuilder pending = null;

        String raw;
        boolean firstLine = true;
        while ((raw = reader.readLine()) != null) {
            if (firstLine && !raw.isEmpty() && raw.charAt(0) == '﻿') raw = raw.substring(1);
            firstLine = false;

            String line = pending == null ? raw.trim() : raw.stripLeading();
            if (pending == null && (line.isEmpty() || commentChars.indexOf(line.charAt(0)) >= 0)) continue;

            if (endsWithOddBackslashes(line)) {
                String body = line.substring(0, line.length() - 1);
                if (pending == null) pending = new StringBuilder(body);
                else pending.append(body);
                continue;
            }

            if (pending != null) {
                pending.append(line);
                lines.add(pending.toString().trim());
                pending = null;
            } else {
                lines.add(line);
            }
        }
        if (pending != null) lines.add(pending.toString().trim());
        return lines;
    }

    private static boolean endsWithOddBackslashes(String line) {
        int count = 0;
        for (int i = line.length() - 1; i >= 0 && line.charAt(i) == '\\'; i--) count++;
        return count % 2 == 1;
    }

    /**
     * Unescapes {@code \\ \t \n \r \f \b \"} and {@code \}{@code uXXXX}. A backslash before any other character is
     * dropped.
     */
    static String unescape(String s) {
        if (s.indexOf('\\') < 0) return s;

        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '\\' || i + 1 >= s.length()) {
                if (c != '\\') out.append(c);
                continue;
            }

            char next = s.charAt(++i);
            switch (next) {
                case 't' -> out.append('\t');
                case 'n' -> out.append('\n');
                case 'r' -> out.append('\r');
                case 'f' -> out.append('\f');
                case 'b' -> out.append('\b');
                case 'u' -> {
                    if (i + 5 <= s.length() && isHex(s, i + 1, i + 5)) {
                        out.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16));
                        i += 4;
                    } else {
                        out.append('u');
                    }
                }
                default -> out.append(next);
            }
        }
        return out.toString();
    }

    private static boolean isHex(String s, int from, int to) {
        for (int i = from; i < to; i++) {
            if (Character.digit(s.charAt(i), 16) < 0) return false;
        }
        return true;
    }
}
