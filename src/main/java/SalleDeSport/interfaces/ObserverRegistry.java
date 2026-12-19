package SalleDeSport.interfaces;

import java.util.List;

public interface ObserverRegistry {

    void subscribe(NotificationObserver observer);

    void unsubscribe(NotificationObserver observer);

    List<NotificationObserver> getObservers();
}