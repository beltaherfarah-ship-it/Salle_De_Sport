package SalleDeSport.interfaces;

import SalleDeSport.model.GymEvent;


@FunctionalInterface
public interface EventPublisher {

    void publish(GymEvent event);
}

