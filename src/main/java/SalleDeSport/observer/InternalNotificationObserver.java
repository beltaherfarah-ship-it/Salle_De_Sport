package SalleDeSport.observer;

public class InternalNotificationObserver implements NotificationObserver {

    static final String STAFF_RECIPIENT = "Gym staff";

    private final NotificationRecorder recorder;
    private final NotificationMessageFormatter formatter;
    private final Consumer<String> output;

    public InternalNotificationObserver(NotificationRecorder recorder, NotificationMessageFormatter formatter,
                                        Consumer<String> output) {
        this.recorder = recorder;
        this.formatter = formatter;
        this.output = output;
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.INTERNAL;
    }

    @Override
    public void update(GymEvent event) {
        String reference = event.memberId() == null ? "" : " (member #" + event.memberId() + ")";
        String message = event.type().getLabel() + reference + ": " + formatter.format(event);
        output.accept("  [INTERNAL -> " + STAFF_RECIPIENT + "] " + message);
        recorder.record(new Notification(null, event.memberId(), getChannel(), event.type(),
                STAFF_RECIPIENT, message, event.occurredAt()));
    }
}

