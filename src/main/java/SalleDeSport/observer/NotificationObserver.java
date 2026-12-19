package SalleDeSport.observer;


public interface NotificationObserver {

    NotificationChannel getChannel();

    void update(GymEvent event);
}
