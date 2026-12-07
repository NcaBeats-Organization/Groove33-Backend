package com.groove33.backend.common;

import java.text.Normalizer;
import java.util.Locale;

public final class Slugifier {

    private Slugifier() {
    }

    public static String slugify(String value) {
        if (value == null) return "blog";

        String slug = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");

        if (slug.isBlank()) return "blog";
        return slug.length() > 170 ? slug.substring(0, 170).replaceAll("-$", "") : slug;
    }
}
