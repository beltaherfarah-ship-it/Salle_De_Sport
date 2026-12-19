package SalleDeSport.util;


public record TimeRange(LocalTime start, LocalTime end) {

    public TimeRange {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("Time range end must be after start: " + start + "-" + end);
        }
    }

    /** Parses "HH:mm-HH:mm". */
    public static TimeRange parse(String text) {
        String[] parts = text.trim().split("-");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid time range: " + text);
        }
        return new TimeRange(DateTimeUtils.parseTime(parts[0]), DateTimeUtils.parseTime(parts[1]));
    }

    public boolean contains(LocalTime time) {
        return !time.isBefore(start) && time.isBefore(end);
    }

    @Override
    public String toString() {
        return DateTimeUtils.format(start) + "-" + DateTimeUtils.format(end);
    }
}
