package SalleDeSport.observer;


public class SmsNotificationObserver implements NotificationObserver {

    static final int MAX_SMS_LENGTH = 160;

    private final NotificationRecorder recorder;
    private final NotificationMessageFormatter formatter;
    private final Consumer<String> output;

    public SmsNotificationObserver(NotificationRecorder recorder, NotificationMessageFormatter formatter,
                                   Consumer<String> output) {
        this.recorder = recorder;
        this.formatter = formatter;
        this.output = output;
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.SMS;
    }

    @Override
    public void update(GymEvent event) {
        if (event.phone() == null || event.phone().isBlank()) {
            return;
        }
        String message = formatter.format(event);
        if (message.length() > MAX_SMS_LENGTH) {
            message = message.substring(0, MAX_SMS_LENGTH - 3) + "...";
        }
        output.accept("  [SMS -> " + event.phone() + "] " + message);
        recorder.record(new Notification(null, event.memberId(), getChannel(), event.type(),
                event.phone(), message, event.occurredAt()));
    }
}

