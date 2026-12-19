package SalleDeSport.enums;

public enum NotificationEvent {
    MEMBER_REGISTERED("New member registration"),
    RESERVATION_CONFIRMED("Reservation confirmation"),
    RESERVATION_CANCELLED("Reservation cancellation"),
    COURSE_SCHEDULE_CHANGED("Course schedule modification");

    private final String label;

    NotificationEvent(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
