package com.indigo.constants;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public final class MasterCatalogConstants {
    public static final String CATALOG_VERSION = "1.beta";
    public static final String CATALOG_SOURCE = "test";
    public static final DateTimeFormatter CATALOG_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);

    private MasterCatalogConstants() {
    }
}
