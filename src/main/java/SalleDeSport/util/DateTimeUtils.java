package SalleDeSport.util;


public final class DateTimeUtils {

    public static final DateTimeFormatter DATE = DateTimeFormatter.ISO_LOCAL_DATE;          // 2026-12-31
    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");      // 18:30
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DateTimeUtils() {
    }

    public static String format(LocalDate date) {
        return date == null ? null : date.format(DATE);
    }

    public static String format(LocalTime time) {
        return time == null ? null : time.format(TIME);
    }

    public static String format(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.format(DATE_TIME);
    }

    public static LocalDate parseDate(String text) {
        return LocalDate.parse(text.trim(), DATE);
    }

    public static LocalTime parseTime(String text) {
        return LocalTime.parse(text.trim(), TIME);
    }

    public static LocalDateTime parseDateTime(String text) {
        return LocalDateTime.parse(text.trim(), DATE_TIME);
    }

    /** Returns true when the text is a valid yyyy-MM-dd date. */
    public static boolean isValidDate(String text) {
        try {
            parseDate(text);
            return true;
        } catch (DateTimeParseException | NullPointerException e) {
            return false;
        }
    }

    /** Returns true when the text is a valid HH:mm time. */
    public static boolean isValidTime(String text) {
        try {
            parseTime(text);
            return true;
        } catch (DateTimeParseException | NullPointerException e) {
            return false;
        }
    }
}

