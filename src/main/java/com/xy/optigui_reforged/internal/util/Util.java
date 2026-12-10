package com.xy.optigui_reforged.internal.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Small string and collection helpers shared by the selectors and loaders.
 */
public final class Util {
    private Util() {
    }

    /**
     * Converts {@code "true"} and {@code "false"} (any case) to a boolean, anything else to {@code null}.
     */
    public static Boolean toBoolean(String s) {
        if (s == null) return null;
        return switch (s.toLowerCase(Locale.ROOT)) {
            case "true" -> Boolean.TRUE;
            case "false" -> Boolean.FALSE;
            default -> null;
        };
    }

    /**
     * Converts {@code "true"} and {@code "false"} (any case) to a boolean, and throws on anything else.
     */
    public static boolean toBooleanStrict(String s) {
        Boolean result = toBoolean(s);
        if (result == null) throw new IllegalArgumentException("The string doesn't represent a boolean value: " + s);
        return result;
    }

    /**
     * Removes one leading {@code (} and one trailing {@code )} if present.
     */
    public static String trimParentheses(String s) {
        String result = s.startsWith("(") ? s.substring(1) : s;
        return result.endsWith(")") ? result.substring(0, result.length() - 1) : result;
    }

    /**
     * Splits {@code s} at any of {@code delimiters}, keeping only the non-empty parts.
     *
     * @return The parts, or {@code null} if there were none
     */
    public static List<String> splitIgnoreEmpty(String s, char... delimiters) {
        List<String> parts = new ArrayList<>();
        int start = 0;
        for (int i = 0; i <= s.length(); i++) {
            if (i == s.length() || isDelimiter(s.charAt(i), delimiters)) {
                if (i > start) parts.add(s.substring(start, i));
                start = i + 1;
            }
        }
        return parts.isEmpty() ? null : parts;
    }

    private static boolean isDelimiter(char c, char[] delimiters) {
        for (char d : delimiters) {
            if (c == d) return true;
        }
        return false;
    }

    /**
     * Maps every element with {@code transform}, keeping the non-null results. If any element maps to {@code null},
     * {@code onFail} is called once with all the failed elements.
     */
    public static <T, R> List<R> mapNotNull(Collection<T> source, Function<T, R> transform, Consumer<List<T>> onFail) {
        List<R> result = new ArrayList<>(source.size());
        List<T> failed = new ArrayList<>();

        for (T element : source) {
            R transformed = transform.apply(element);
            if (transformed != null) result.add(transformed);
            else failed.add(element);
        }

        if (!failed.isEmpty()) onFail.accept(failed);
        return result;
    }

    /**
     * Joins the elements as {@code `a`, `b`}, for error messages.
     */
    public static String joinNotFound(Collection<?> elements) {
        StringBuilder builder = new StringBuilder();
        boolean first = true;
        for (Object element : elements) {
            if (!first) builder.append(", ");
            builder.append('`').append(element).append('`');
            first = false;
        }
        return builder.toString();
    }

    /**
     * Unescapes Java string escapes: {@code \b \t \n \f \r \" \' \\}, octal {@code \0} to {@code \377}, and
     * {@code \}{@code uXXXX} (with any number of {@code u}s and an optional {@code +}). A backslash before any other
     * character is dropped, and a trailing lone backslash is removed.
     */
    public static String unescapeJava(String s) {
        if (s == null) return null;
        if (s.indexOf('\\') < 0) return s;

        StringBuilder out = new StringBuilder(s.length());
        int i = 0;
        int n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            if (c != '\\') {
                out.append(c);
                i++;
                continue;
            }
            if (i + 1 >= n) {
                i++;
                continue;
            }

            char next = s.charAt(i + 1);
            switch (next) {
                case 'b' -> { out.append('\b'); i += 2; }
                case 't' -> { out.append('\t'); i += 2; }
                case 'n' -> { out.append('\n'); i += 2; }
                case 'f' -> { out.append('\f'); i += 2; }
                case 'r' -> { out.append('\r'); i += 2; }
                case '"', '\'', '\\' -> { out.append(next); i += 2; }
                case 'u' -> {
                    int j = i + 1;
                    while (j < n && s.charAt(j) == 'u') j++;
                    if (j < n && s.charAt(j) == '+') j++;
                    if (j + 4 <= n && isHex(s, j, j + 4)) {
                        out.append((char) Integer.parseInt(s.substring(j, j + 4), 16));
                        i = j + 4;
                    } else {
                        throw new IllegalArgumentException("Less than 4 hex digits in unicode value: '" + s.substring(i) + "'");
                    }
                }
                default -> {
                    if (next >= '0' && next <= '7') {
                        int maxDigits = next <= '3' ? 3 : 2;
                        int j = i + 1;
                        int end = Math.min(n, j + maxDigits);
                        int k = j;
                        while (k < end && s.charAt(k) >= '0' && s.charAt(k) <= '7') k++;
                        out.append((char) Integer.parseInt(s.substring(j, k), 8));
                        i = k;
                    } else {
                        out.append(next);
                        i += 2;
                    }
                }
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
