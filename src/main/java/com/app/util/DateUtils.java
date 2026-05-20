package com.app.util;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public final class DateUtils {
    public static final ZoneId          UTC              = ZoneId.of("UTC");
    public static final DateTimeFormatter DISPLAY_FMT    = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
    public static final DateTimeFormatter ISO_FMT        = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    private DateUtils() {}

    public static Instant    nowUtc()                  { return Instant.now(Clock.systemUTC()); }
    public static LocalDate  today()                   { return LocalDate.now(UTC); }
    public static String     formatDisplay(Instant i)  { return DISPLAY_FMT.format(i.atZone(UTC)); }
    public static String     formatIso(Instant i)      { return ISO_FMT.format(i.atZone(UTC)); }
    public static Instant    toInstant(LocalDate d)    { return d.atStartOfDay(UTC).toInstant(); }
    public static LocalDate  toLocalDate(Instant i)    { return i.atZone(UTC).toLocalDate(); }
    public static Instant    fromDate(Date d)           { return d == null ? null : d.toInstant(); }
    public static Date       toDate(Instant i)          { return i == null ? null : Date.from(i); }
}