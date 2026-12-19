package com.gym.repository;

import com.gym.TestFixtures;
import com.gym.database.SqlExecutor;
import com.gym.enums.MemberStatus;
import com.gym.enums.MembershipType;
import com.gym.enums.ReservationStatus;
import com.gym.enums.TimePeriod;
import com.gym.exception.BusinessRuleException;
import com.gym.exception.DataAccessException;
import com.gym.model.Course;
import com.gym.model.Member;
import com.gym.model.Reservation;
import com.gym.model.ReservationDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests of the reservation repository, including the transactions
 * that keep reservation statuses and course capacity consistent.
 */
class ReservationRepositoryIntegrationTest {

    @TempDir
    Path folder;

    private ReservationRepository reservations;
    private CourseRepository courses;
    private Member alice;
    private Member bob;
    private Course course;

    @BeforeEach
    void setUp() {
        SqlExecutor sql = TestDatabase.executor(folder);
        reservations = new SqliteReservationRepository(sql);
        courses = new SqliteCourseRepository(sql);
        MemberRepository members = new SqliteMemberRepository(sql);
        alice = members.save(new Member("Alice", "Martin", "alice@mail.com", "0612345678", MembershipType.STUDENT,
                TestFixtures.TODAY, MemberStatus.ACTIVE));
        bob = members.save(new Member("Bob", "Smith", "bob@mail.com", "0687654321", MembershipType.PREMIUM,
                TestFixtures.TODAY, MemberStatus.ACTIVE));
        course = courses.save(new Course("Boxing", "", "Karim", TestFixtures.TODAY.plusDays(1), LocalTime.of(18, 0),
                LocalTime.of(19, 0), 1));
    }

    private Reservation pending(Member member) {
        return reservations.save(new Reservation(member.getId(), course.getId(), 7.0, TimePeriod.PEAK, TestFixtures.NOW));
    }

    private int availablePlaces() {
        return courses.findById(course.getId()).orElseThrow().getAvailablePlaces();
    }

    @Test
    void savedReservationCanBeReadBack() {
        Reservation saved = pending(alice);

        Reservation loaded = reservations.findById(saved.getId()).orElseThrow();
        assertEquals(ReservationStatus.PENDING, loaded.getStatus());
        assertEquals(7.0, loaded.getPrice());
        assertEquals(TestFixtures.NOW, loaded.getCreatedAt());
        assertTrue(reservations.existsActive(alice.getId(), course.getId()));
        assertEquals(1, reservations.countActiveByMemberId(alice.getId()));
        assertEquals(1, reservations.countActiveByCourseId(course.getId()));
        assertEquals(1, reservations.findByCourseId(course.getId()).size());
    }

    @Test
    void confirmationUpdatesStatusAndCapacityTogether() {
        Reservation reservation = pending(alice);
        reservation.confirm(TestFixtures.NOW.plusMinutes(5));

        reservations.updateStatusAndCapacity(reservation, -1);

        assertEquals(ReservationStatus.CONFIRMED, reservations.findById(reservation.getId()).orElseThrow().getStatus());
        assertEquals(0, availablePlaces());
    }

    @Test
    void confirmationOnFullCourseIsRolledBack() {
        Reservation first = pending(alice);
        first.confirm(TestFixtures.NOW);
        reservations.updateStatusAndCapacity(first, -1);           // course now full (capacity 1)

        Reservation second = pending(bob);
        second.confirm(TestFixtures.NOW);
        assertThrows(BusinessRuleException.class, () -> reservations.updateStatusAndCapacity(second, -1));

        // nothing was written: status still PENDING and capacity unchanged
        assertEquals(ReservationStatus.PENDING, reservations.findById(second.getId()).orElseThrow().getStatus());
        assertEquals(0, availablePlaces());
    }

    @Test
    void cancellationOfConfirmedReservationReleasesThePlace() {
        Reservation reservation = pending(alice);
        reservation.confirm(TestFixtures.NOW);
        reservations.updateStatusAndCapacity(reservation, -1);

        reservation.cancel(TestFixtures.NOW.plusHours(1));
        reservations.updateStatusAndCapacity(reservation, 1);

        Reservation loaded = reservations.findById(reservation.getId()).orElseThrow();
        assertEquals(ReservationStatus.CANCELLED, loaded.getStatus());
        assertEquals(TestFixtures.NOW.plusHours(1), loaded.getUpdatedAt());
        assertEquals(1, availablePlaces());
        assertFalse(reservations.existsActive(alice.getId(), course.getId()));
    }

    @Test
    void capacityCannotExceedMaximum() {
        Reservation reservation = pending(alice);
        reservation.cancel(TestFixtures.NOW);
        assertThrows(BusinessRuleException.class, () -> reservations.updateStatusAndCapacity(reservation, 1));
    }

    @Test
    void databasePreventsTwoActiveReservationsForTheSameCourse() {
        pending(alice);
        assertThrows(DataAccessException.class, () -> pending(alice));
    }

    @Test
    void newReservationIsAllowedAfterCancellation() {
        Reservation reservation = pending(alice);
        reservation.cancel(TestFixtures.NOW);
        reservations.updateStatusAndCapacity(reservation, 0);

        Reservation again = pending(alice);
        assertTrue(again.getId() > reservation.getId());
    }

    @Test
    void detailsJoinMemberAndCourse() {
        Reservation r1 = pending(alice);
        Reservation r2 = pending(bob);
        r2.cancel(TestFixtures.NOW);
        reservations.updateStatusAndCapacity(r2, 0);

        List<ReservationDetails> all = reservations.findAllDetails();
        assertEquals(2, all.size());
        assertEquals("Alice Martin", all.get(0).memberName());
        assertEquals("Boxing", all.get(0).courseName());
        assertEquals(1, reservations.findActiveDetails().size());
        assertEquals(r1.getId(), reservations.findDetailsByMemberId(alice.getId()).get(0).reservationId());
    }
}
