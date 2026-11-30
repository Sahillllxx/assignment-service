package com.indigo.compute.query;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.util.StringUtils;

/** Direct reverse-index lookups; never scan indexes to compensate for unnormalized writes. */
public final class QueryIndexLookup {
    private QueryIndexLookup() {
    }

    public static <T> List<T> values(Map<String, List<T>> index, String key) {
        List<T> values = value(index, key);
        return values == null ? List.of() : values;
    }

    public static <T> T value(Map<String, T> index, String key) {
        if (index == null || !StringUtils.hasText(key)) {
            return null;
        }
        String trimmed = key.trim();
        T value = index.get(trimmed.toUpperCase(Locale.ROOT));
        return value != null ? value : index.get(trimmed);
    }
}