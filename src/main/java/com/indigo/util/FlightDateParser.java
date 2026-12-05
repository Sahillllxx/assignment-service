package com.indigo.util;

import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;

@Slf4j
public final class FlightDateParser {

    private static final int ISO_DATE_LENGTH = 10;

    private FlightDateParser() {
    }

    public static LocalDate parseDateOfOrigin(String rawDate) {
        if (rawDate == null || rawDate.isBlank()) {
            return null;
        }

        String date = rawDate.trim();
        try {
            return Instant.parse(date).atZone(ZoneOffset.UTC).toLocalDate();
        } catch (DateTimeParseException instantFailure) {
            try {
                return LocalDate.parse(date.substring(0, Math.min(ISO_DATE_LENGTH, date.length())));
            } catch (DateTimeParseException dateFailure) {
                log.warn("Unable to parse flight date '{}': {}", date, dateFailure.getMessage());
                return null;
            }
        }
    }
}
