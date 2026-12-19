package SalleDeSport.model;

public record Notification(Integer id, Integer memberId, NotificationChannel channel, NotificationEvent event,
                           String recipient, String message, LocalDateTime createdAt) {

    public Notification withId(int newId) {
        return new Notification(newId, memberId, channel, event, recipient, message, createdAt);
    }
}

