package com.gym.repository;

import com.gym.TestFixtures;
import com.gym.database.SqlExecutor;
import com.gym.enums.MemberStatus;
import com.gym.enums.MembershipType;
import com.gym.enums.NotificationChannel;
import com.gym.enums.NotificationEvent;
import com.gym.model.Member;
import com.gym.model.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class NotificationRepositoryIntegrationTest {

    @TempDir
    Path folder;

    private NotificationRepository repository;
    private MemberRepository members;
    private Member member;

    @BeforeEach
    void setUp() {
        SqlExecutor sql = TestDatabase.executor(folder);
        repository = new SqliteNotificationRepository(sql);
        members = new SqliteMemberRepository(sql);
        member = members.save(new Member("Alice", "Martin", "alice@mail.com", "0612345678", MembershipType.STUDENT,
                TestFixtures.TODAY, MemberStatus.ACTIVE));
    }

    private Notification notification(Integer memberId, NotificationChannel channel, int minutes) {
        return new Notification(null, memberId, channel, NotificationEvent.RESERVATION_CONFIRMED, "recipient",
                "message", TestFixtures.NOW.plusMinutes(minutes));
    }

    @Test
    void notificationsAreStoredAndReadMostRecentFirst() {
        Notification saved = repository.record(notification(member.getId(), NotificationChannel.EMAIL, 0));
        repository.record(notification(member.getId(), NotificationChannel.SMS, 5));
        repository.record(notification(null, NotificationChannel.INTERNAL, 10));

        assertNotNull(saved.id());
        List<Notification> all = repository.findAll();
        assertEquals(3, all.size());
        assertEquals(NotificationChannel.INTERNAL, all.get(0).channel());
        assertNull(all.get(0).memberId());
        assertEquals(2, repository.findByMemberId(member.getId()).size());
    }

    @Test
    void historyIsKeptWhenTheMemberIsDeleted() {
        repository.record(notification(member.getId(), NotificationChannel.EMAIL, 0));
        members.deleteById(member.getId());

        List<Notification> all = repository.findAll();
        assertEquals(1, all.size());
        assertNull(all.get(0).memberId(), "ON DELETE SET NULL");
    }
}
