package SalleDeSport.observer;

public class EmailNotificationObserver implements NotificationObserver {

    private final NotificationRecorder recorder;
    private final NotificationMessageFormatter formatter;
    private final Consumer<String> output;

    public EmailNotificationObserver(NotificationRecorder recorder, NotificationMessageFormatter formatter,
                                     Consumer<String> output) {
        this.recorder = recorder;
        this.formatter = formatter;
        this.output = output;
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public void update(GymEvent event) {
        if (event.email() == null || event.email().isBlank()) {
            return;
        }
        String message = "Subject: [Gym] " + event.type().getLabel() + " | " + formatter.format(event);
        output.accept("  [EMAIL -> " + event.email() + "] " + message);
        recorder.record(new Notification(null, event.memberId(), getChannel(), event.type(),
                event.email(), message, event.occurredAt()));
    }
}

