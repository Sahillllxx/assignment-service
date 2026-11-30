package com.indigo.compute.util;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

public final class TerminalNormalizer {
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^A-Z0-9]");
    private static final Pattern TERMINAL_PREFIX = Pattern.compile("^(?:TERMINAL|TERM|T)(?=[A-Z0-9])");

    private TerminalNormalizer() {
    }

    public static String normalize(String terminal) {
        if (!StringUtils.hasText(terminal)) {
            return "";
        }
        String compact = NON_ALPHANUMERIC.matcher(terminal.trim().toUpperCase(Locale.ROOT)).replaceAll("");
        if (compact.isEmpty()) {
            return "";
        }
        return TERMINAL_PREFIX.matcher(compact).replaceFirst("");
    }

    public static Set<String> normalizeAll(Collection<String> terminals) {
        if (CollectionUtils.isEmpty(terminals)) {
            return Set.of();
        }
        Set<String> normalized = new LinkedHashSet<>();
        for (String terminal : terminals) {
            String value = normalize(terminal);
            if (!value.isEmpty()) {
                normalized.add(value);
            }
        }
        return normalized;
    }
}
