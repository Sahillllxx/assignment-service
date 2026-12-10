package com.indigo.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

@Slf4j
public final class MasterCatalogDateParser {

    private MasterCatalogDateParser() {
    }

    // Accepts "2025-04-30T00:00:00Z" or "2025-04-30"; blank or unparseable values return null.
    public static Instant parse(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String trimmed = value.trim();
        try {
            return trimmed.contains("T")
                    ? Instant.parse(trimmed)
                    : LocalDate.parse(trimmed).atStartOfDay(ZoneOffset.UTC).toInstant();
        } catch (DateTimeParseException exception) {
            log.warn("Ignoring unparseable master catalog date: {}", value);
            return null;
        }
    }

    // A date at 00:00 UTC is treated as covering that whole calendar day.
    public static Instant endOfDayIfMidnight(Instant value) {
        if (value == null || !value.equals(value.truncatedTo(ChronoUnit.DAYS))) {
            return value;
        }
        return value.plus(1, ChronoUnit.DAYS).minusNanos(1);
    }
}
