package com.gym.observer;

import com.gym.TestFixtures;
import com.gym.enums.NotificationChannel;
import com.gym.enums.NotificationEvent;
import com.gym.model.GymEvent;
import com.gym.model.Notification;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of the three concrete observers (simulated channels).
 */
class NotificationObserversTest {

    private final List<Notification> recorded = new ArrayList<>();
    private final List<String> printed = new ArrayList<>();
    private final NotificationMessageFormatter formatter = new NotificationMessageFormatter();

    private Notification record(Notification notification) {
        recorded.add(notification);
        return notification;
    }

    private GymEvent event(NotificationEvent type, String email, String phone, String details) {
        return new GymEvent(type, 7, "Alice Martin", email, phone, details, TestFixtures.NOW);
    }

    @Test
    void emailObserverSendsAndRecordsAnEmail() {
        new EmailNotificationObserver(this::record, formatter, printed::add)
                .update(event(NotificationEvent.MEMBER_REGISTERED, "alice@mail.com", "+33612345678", null));

        assertEquals(1, recorded.size());
        Notification n = recorded.get(0);
        assertEquals(NotificationChannel.EMAIL, n.channel());
        assertEquals("alice@mail.com", n.recipient());
        assertEquals(7, n.memberId());
        assertTrue(n.message().startsWith("Subject: [Gym] New member registration"));
        assertTrue(printed.get(0).contains("[EMAIL -> alice@mail.com]"));
    }

    @Test
    void emailObserverIgnoresEventsWithoutEmail() {
        new EmailNotificationObserver(this::record, formatter, printed::add)
                .update(event(NotificationEvent.MEMBER_REGISTERED, " ", "+33612345678", null));
        assertTrue(recorded.isEmpty());
        assertTrue(printed.isEmpty());
    }

    @Test
    void smsObserverSendsShortMessages() {
        String longDetails = "x".repeat(300);
        new SmsNotificationObserver(this::record, formatter, printed::add)
                .update(event(NotificationEvent.RESERVATION_CANCELLED, "alice@mail.com", "+33612345678", longDetails));

        Notification n = recorded.get(0);
        assertEquals(NotificationChannel.SMS, n.channel());
        assertEquals("+33612345678", n.recipient());
        assertEquals(SmsNotificationObserver.MAX_SMS_LENGTH, n.message().length());
        assertTrue(n.message().endsWith("..."));
    }

    @Test
    void smsObserverIgnoresEventsWithoutPhone() {
        new SmsNotificationObserver(this::record, formatter, printed::add)
                .update(event(NotificationEvent.MEMBER_REGISTERED, "alice@mail.com", null, null));
        assertTrue(recorded.isEmpty());
    }

    @Test
    void internalObserverNotifiesTheStaff() {
        new InternalNotificationObserver(this::record, formatter, printed::add)
                .update(event(NotificationEvent.COURSE_SCHEDULE_CHANGED, null, null, "Course: Yoga."));

        Notification n = recorded.get(0);
        assertEquals(NotificationChannel.INTERNAL, n.channel());
        assertEquals(InternalNotificationObserver.STAFF_RECIPIENT, n.recipient());
        assertTrue(n.message().contains("member #7"));
        assertTrue(n.message().contains("schedule of your course has changed"));
    }

    @Test
    void formatterProducesOneMessagePerEventType() {
        for (NotificationEvent type : NotificationEvent.values()) {
            String text = formatter.format(new GymEvent(type, null, null, null, null, null, TestFixtures.NOW));
            assertTrue(text.contains("member"), type + " -> " + text);
        }
    }
}
