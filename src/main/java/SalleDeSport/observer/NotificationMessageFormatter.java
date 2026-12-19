package SalleDeSport.observer;

public class NotificationMessageFormatter {

    public String format(GymEvent event) {
        String name = event.memberName() == null ? "member" : event.memberName();
        String details = event.details() == null ? "" : " " + event.details();
        return switch (event.type()) {
            case MEMBER_REGISTERED -> "Welcome " + name + "! Your registration is complete." + details;
            case RESERVATION_CONFIRMED -> "Hello " + name + ", your reservation is confirmed." + details;
            case RESERVATION_CANCELLED -> "Hello " + name + ", your reservation has been cancelled." + details;
            case COURSE_SCHEDULE_CHANGED -> "Hello " + name + ", the schedule of your course has changed." + details;
        };
    }
}
