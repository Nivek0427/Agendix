package com.agendix.mapper;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

public final class DateTimeMapper {

    public static final ZoneId OPERATIVE_ZONE = ZoneId.of("America/Bogota");

    private DateTimeMapper() {
    }

    public static OffsetDateTime toOffset(LocalDateTime value) {
        return value == null ? null : value.atZone(OPERATIVE_ZONE).toOffsetDateTime();
    }

    public static LocalDateTime toLocal(OffsetDateTime value) {
        return value == null ? null : value.atZoneSameInstant(OPERATIVE_ZONE).toLocalDateTime().withNano(0);
    }
}
