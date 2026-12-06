package hn.unah.choluteca.lab.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Formateo y parseo uniforme de fechas y horas en pantalla.
 */
public final class DateTimeUtil {

    public static final DateTimeFormatter DISPLAY_DT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter TIME_HM = DateTimeFormatter.ofPattern("HH:mm");

    private DateTimeUtil() {
    }

    public static String format(LocalDateTime dt) {
        return dt == null ? "—" : dt.format(DISPLAY_DT);
    }

    public static String format(LocalDate date) {
        return date == null ? "—" : date.format(DISPLAY_DATE);
    }

    public static LocalTime parseTime(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalTime.parse(text.trim(), TIME_HM);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
