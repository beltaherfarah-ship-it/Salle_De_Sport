package com.gym.observer;

import com.gym.TestFixtures;
import com.gym.enums.NotificationChannel;
import com.gym.enums.NotificationEvent;
import com.gym.model.GymEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Observer pattern tests on the subject (NotificationCenter).
 */
class NotificationCenterTest {

    private final List<String> warnings = new ArrayList<>();
    private NotificationCenter center;
    private NotificationObserver email;
    private NotificationObserver sms;
    private NotificationObserver internal;
    private final GymEvent event = new GymEvent(NotificationEvent.RESERVATION_CONFIRMED, 1, "Alice Martin",
            "alice@mail.com", "+33612345678", "Course: Yoga", TestFixtures.NOW);

    @BeforeEach
    void setUp() {
        center = new NotificationCenter(warnings::add);
        email = observer(NotificationChannel.EMAIL);
        sms = observer(NotificationChannel.SMS);
        internal = observer(NotificationChannel.INTERNAL);
    }

    private static NotificationObserver observer(NotificationChannel channel) {
        NotificationObserver observer = mock(NotificationObserver.class);
        when(observer.getChannel()).thenReturn(channel);
        return observer;
    }

    @Test
    void allSubscribedObserversAreNotified() {
        center.subscribe(email);
        center.subscribe(sms);
        center.subscribe(internal);

        center.publish(event);

        verify(email).update(event);
        verify(sms).update(event);
        verify(internal).update(event);
    }

    @Test
    void unsubscribedObserverIsNoLongerNotified() {
        center.subscribe(email);
        center.subscribe(sms);
        center.unsubscribe(sms);

        center.publish(event);

        verify(email).update(event);
        verify(sms, never()).update(any());
        assertEquals(1, center.getObservers().size());
    }

    @Test
    void sameObserverIsRegisteredOnlyOnce() {
        center.subscribe(email);
        center.subscribe(email);
        center.publish(event);
        verify(email, times(1)).update(event);
    }

    @Test
    void failingObserverDoesNotBlockTheOthers() {
        doThrow(new IllegalStateException("SMTP down")).when(email).update(any());
        center.subscribe(email);
        center.subscribe(sms);

        center.publish(event);

        verify(sms).update(event);
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).contains("EMAIL"));
    }

    @Test
    void publishingWithoutObserverDoesNothing() {
        center.publish(event);
        assertTrue(center.getObservers().isEmpty());
        assertTrue(warnings.isEmpty());
    }
}
