package SalleDeSport.interfaces;

import SalleDeSport.model.Notification;


@FunctionalInterface
public interface NotificationRecorder {

    Notification record(Notification notification);
}