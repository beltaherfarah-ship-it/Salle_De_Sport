package com.gym;

import com.gym.enums.MemberStatus;
import com.gym.enums.MembershipType;
import com.gym.enums.ReservationStatus;
import com.gym.enums.TimePeriod;
import com.gym.model.Course;
import com.gym.model.Member;
import com.gym.model.Reservation;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;

/**
 * Shared test data. A fixed clock makes every test deterministic.
 */
public final class TestFixtures {

    public static final Clock CLOCK = Clock.fixed(Instant.parse("2026-06-15T10:00:00Z"), ZoneOffset.UTC);
    public static final LocalDate TODAY = LocalDate.of(2026, 6, 15);
    public static final LocalDateTime NOW = LocalDateTime.of(2026, 6, 15, 10, 0);

    private TestFixtures() {
    }

    public static Member member(int id, MembershipType type) {
        return new Member(id, "Alice", "Martin", "alice" + id + "@mail.com", "+33612345678", type,
                TODAY.minusDays(10), MemberStatus.ACTIVE);
    }

    /** A course in two days, lasting one hour. */
    public static Course course(int id, LocalTime start, int maxCapacity, int availablePlaces) {
        return new Course(id, "Yoga", "Relaxing yoga", "Sophie Laurent", TODAY.plusDays(2), start,
                start.plusHours(1), maxCapacity, availablePlaces);
    }

    public static Reservation reservation(int id, int memberId, int courseId, ReservationStatus status) {
        return new Reservation(id, memberId, courseId, 10.0, TimePeriod.PEAK, status, NOW, NOW);
    }
}
