package SalleDeSport.service;

public class NotificationService {

    private final NotificationHistoryReader history;
    private final ObserverRegistry registry;
    private final Map<NotificationChannel, NotificationObserver> availableObservers =
            new EnumMap<>(NotificationChannel.class);

    public NotificationService(NotificationHistoryReader history, ObserverRegistry registry,
                               List<NotificationObserver> availableObservers) {
        this.history = history;
        this.registry = registry;
        availableObservers.forEach(observer -> this.availableObservers.put(observer.getChannel(), observer));
    }

    public List<Notification> getHistory() {
        return history.findAll();
    }

    public List<Notification> getHistoryForMember(int memberId) {
        return history.findByMemberId(memberId);
    }

    public boolean isEnabled(NotificationChannel channel) {
        return registry.getObservers().stream().anyMatch(o -> o.getChannel() == channel);
    }

    /** Status (enabled / disabled) of every known channel. */
    public Map<NotificationChannel, Boolean> getChannelStatus() {
        Map<NotificationChannel, Boolean> status = new EnumMap<>(NotificationChannel.class);
        availableObservers.keySet().forEach(channel -> status.put(channel, isEnabled(channel)));
        return status;
    }

    public void enable(NotificationChannel channel) {
        registry.subscribe(observerFor(channel));
    }

    public void disable(NotificationChannel channel) {
        registry.unsubscribe(observerFor(channel));
    }

    private NotificationObserver observerFor(NotificationChannel channel) {
        NotificationObserver observer = availableObservers.get(channel);
        if (observer == null) {
            throw new IllegalArgumentException("No observer available for channel " + channel);
        }
        return observer;
    }
}

