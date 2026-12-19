package com.gym.service;

import com.gym.enums.NotificationChannel;
import com.gym.interfaces.NotificationHistoryReader;
import com.gym.observer.NotificationCenter;
import com.gym.observer.NotificationObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationServiceTest {

    private NotificationHistoryReader history;
    private NotificationCenter center;
    private NotificationService service;

    @BeforeEach
    void setUp() {
        history = mock(NotificationHistoryReader.class);
        center = new NotificationCenter(message -> { });
        NotificationObserver email = mock(NotificationObserver.class);
        when(email.getChannel()).thenReturn(NotificationChannel.EMAIL);
        NotificationObserver sms = mock(NotificationObserver.class);
        when(sms.getChannel()).thenReturn(NotificationChannel.SMS);
        center.subscribe(email);
        service = new NotificationService(history, center, List.of(email, sms));
    }

    @Test
    void channelsCanBeEnabledAndDisabled() {
        assertTrue(service.isEnabled(NotificationChannel.EMAIL));
        assertFalse(service.isEnabled(NotificationChannel.SMS));

        service.enable(NotificationChannel.SMS);
        service.disable(NotificationChannel.EMAIL);

        assertTrue(service.isEnabled(NotificationChannel.SMS));
        assertFalse(service.isEnabled(NotificationChannel.EMAIL));
        assertEquals(2, service.getChannelStatus().size());
        assertEquals(1, center.getObservers().size());
    }

    @Test
    void unknownChannelIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.enable(NotificationChannel.INTERNAL));
    }

    @Test
    void historyIsReadFromTheRepository() {
        when(history.findAll()).thenReturn(List.of());
        when(history.findByMemberId(3)).thenReturn(List.of());
        assertTrue(service.getHistory().isEmpty());
        assertTrue(service.getHistoryForMember(3).isEmpty());
        verify(history).findByMemberId(3);
    }
}
