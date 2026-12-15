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
