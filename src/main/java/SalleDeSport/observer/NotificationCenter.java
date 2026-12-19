package SalleDeSport.observer;


public class NotificationCenter implements EventPublisher, ObserverRegistry {

    private final List<NotificationObserver> observers = new CopyOnWriteArrayList<>();
    private final Consumer<String> warningOutput;

    public NotificationCenter() {
        this(System.err::println);
    }

    public NotificationCenter(Consumer<String> warningOutput) {
        this.warningOutput = Objects.requireNonNull(warningOutput);
    }

    @Override
    public void subscribe(NotificationObserver observer) {
        Objects.requireNonNull(observer, "observer");
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void unsubscribe(NotificationObserver observer) {
        observers.remove(observer);
    }

    @Override
    public List<NotificationObserver> getObservers() {
        return List.copyOf(observers);
    }

    @Override
    public void publish(GymEvent event) {
        for (NotificationObserver observer : observers) {
            try {
                observer.update(event);
            } catch (RuntimeException e) {
                warningOutput.accept("[WARNING] " + observer.getChannel() + " notification failed: " + e.getMessage());
            }
        }
    }
}

