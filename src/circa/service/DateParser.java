package circa.service;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public final class DateParser {
    public static final String FORMAT_HINT = "MM/dd/yyyy";

    private static final DateTimeFormatter US_DATE =
            DateTimeFormatter.ofPattern("M/d/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private DateParser() {
    }

    /** Parses a full date (MM/dd/yyyy or yyyy-MM-dd). A blank text gives null. */
    public static LocalDate parseDate(String text) throws LibraryException {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) {
            return null;
        }
        LocalDate date = tryFullDate(value);
        if (date == null) {
            throw new LibraryException("Enter the date as " + FORMAT_HINT + " (for example 03/15/2024).");
        }
        return date;
    }

    /** Start of a search range. Accepts a full date or just a year (which means January 1). */
    public static LocalDate parseRangeStart(String text) throws LibraryException {
        return parseRange(text, true);
    }

    /** End of a search range. Accepts a full date or just a year (which means December 31). */
    public static LocalDate parseRangeEnd(String text) throws LibraryException {
        return parseRange(text, false);
    }

    private static LocalDate parseRange(String text, boolean start) throws LibraryException {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) {
            return null;
        }
        if (value.matches("\\d{4}")) {
            int year = Integer.parseInt(value);
            return start ? LocalDate.of(year, 1, 1) : LocalDate.of(year, 12, 31);
        }
        LocalDate date = tryFullDate(value);
        if (date == null) {
            throw new LibraryException("Enter a date as " + FORMAT_HINT + " (for example 03/15/2024) or just a year (2024).");
        }
        return date;
    }

    private static LocalDate tryFullDate(String value) {
        try {
            if (value.matches("\\d{4}-\\d{1,2}-\\d{1,2}")) {
                return LocalDate.parse(value);
            }
            return LocalDate.parse(value, US_DATE);
        } catch (DateTimeException e) {
            return null;
        }
    }

    /** True when no range is set, or when the value lies inside it (both ends included). */
    public static boolean inRange(LocalDate value, LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            return true;
        }
        if (value == null) {
            return false;
        }
        return (from == null || !value.isBefore(from)) && (to == null || !value.isAfter(to));
    }
}
