package com.app.validation;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class StringUtils {
    private static final Pattern NON_ALPHANUM = Pattern.compile("[^a-z0-9-]");
    private static final Pattern MULTI_DASH   = Pattern.compile("-+");

    private StringUtils() {}

    public static boolean isBlank(String s) { return s == null || s.isBlank(); }

    public static String toSlug(String input) {
        if (input == null) return "";
        String n = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return MULTI_DASH.matcher(
                NON_ALPHANUM.matcher(n.toLowerCase().replace(" ", "-")).replaceAll("")
        ).replaceAll("-").replaceAll("^-|-$", "");
    }

    public static String mask(String input, int visibleChars) {
        if (isBlank(input)) return input;
        int len = input.length();
        return visibleChars >= len ? input
                : "*".repeat(len - visibleChars) + input.substring(len - visibleChars);
    }

    public static String toTitleCase(String input) {
        if (isBlank(input)) return input;
        return Arrays.stream(input.trim().toLowerCase().split("\\s+"))
                .map(w -> Character.toUpperCase(w.charAt(0)) + w.substring(1))
                .collect(Collectors.joining(" "));
    }

    public static String truncate(String input, int max) {
        return (isBlank(input) || input.length() <= max)
                ? input : input.substring(0, max - 1) + "…";
    }
}