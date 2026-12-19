package com.gym.integration;

import com.gym.ApplicationContext;
import com.gym.TestFixtures;
import com.gym.enums.MembershipType;
import com.gym.enums.NotificationEvent;
import com.gym.enums.ReservationStatus;
import com.gym.exception.BusinessRuleException;
import com.gym.exception.DuplicateEntityException;
import com.gym.facade.BookingResult;
import com.gym.facade.GymFacade;
import com.gym.facade.RegistrationResult;
import com.gym.model.Course;
import com.gym.model.Member;
import com.gym.model.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end tests: real services, real repositories, isolated SQLite file, fixed clock.
 */
class GymWorkflowIntegrationTest {

    @TempDir
    Path folder;

    private final List<String> consoleOutput = new ArrayList<>();
    private ApplicationContext context;
    private GymFacade facade;

    @BeforeEach
    void setUp() {
        context = new ApplicationContext(folder.resolve("gym.db"), TestFixtures.CLOCK, consoleOutput::add, false);
        facade = context.getFacade();
    }

    private Member register(String firstName, String email, MembershipType type) {
        return facade.registerMember(firstName, "Tester", email, "0612345678", type, false).member();
    }

    private Course createCourse(int capacity, LocalTime start) {
        return context.getCourseService().create("Boxing", "Small group", "Karim", TestFixtures.TODAY.plusDays(3),
                start, start.plusHours(1), capacity);
    }

    private int placesOf(Course course) {
        return context.getCourseService().findById(course.getId()).getAvailablePlaces();
    }

    @Test
    void registrationCreatesMemberMembershipAndNotifications() {
        RegistrationResult result = facade.registerMember("Emma", "Leroy", "emma@mail.com", "0612345678",
                MembershipType.PREMIUM, true);

        Member member = result.member();
        assertEquals(93.0, result.subscription().getMonthlyPrice());
        assertTrue(context.getMembershipService().findActiveMembership(member.getId()).isPresent());
        List<Notification> history = context.getNotificationService().getHistoryForMember(member.getId());
        assertEquals(3, history.size());
        assertTrue(history.stream().allMatch(n -> n.event() == NotificationEvent.MEMBER_REGISTERED));
        assertEquals(3, consoleOutput.size());
    }

    @Test
    void bookingAndCancellationKeepCapacityConsistent() {
        Member member = register("Alice", "alice@mail.com", MembershipType.STUDENT);
        Course course = createCourse(5, LocalTime.of(18, 0));

        BookingResult booking = facade.bookCourse(member.getId(), course.getId());
        assertEquals(ReservationStatus.CONFIRMED, booking.reservation().getStatus());
        assertEquals(7.0, booking.reservation().getPrice(), 0.001);
        assertEquals(4, placesOf(course));

        facade.cancelReservation(booking.reservation().getId());
        assertEquals(5, placesOf(course));
        assertEquals(ReservationStatus.CANCELLED,
                context.getReservationService().findById(booking.reservation().getId()).getStatus());
    }

    @Test
    void fullCourseRejectsNewBookings() {
        Member alice = register("Alice", "alice@mail.com", MembershipType.STUDENT);
        Member bob = register("Bob", "bob@mail.com", MembershipType.STANDARD);
        Course course = createCourse(1, LocalTime.of(10, 0));

        facade.bookCourse(alice.getId(), course.getId());

        assertThrows(BusinessRuleException.class, () -> facade.bookCourse(bob.getId(), course.getId()));
        assertEquals(0, placesOf(course));
    }

    @Test
    void pendingReservationsCannotOverbookTheCourse() {
        Member alice = register("Alice", "alice@mail.com", MembershipType.STUDENT);
        Member bob = register("Bob", "bob@mail.com", MembershipType.STANDARD);
        Course course = createCourse(1, LocalTime.of(10, 0));

        int first = context.getReservationService().create(alice.getId(), course.getId()).getId();
        int second = context.getReservationService().create(bob.getId(), course.getId()).getId();
        context.getReservationService().confirm(first);

        assertThrows(BusinessRuleException.class, () -> context.getReservationService().confirm(second));
        assertEquals(ReservationStatus.PENDING, context.getReservationService().findById(second).getStatus());
        assertEquals(0, placesOf(course));
    }

    @Test
    void duplicateBookingIsRejected() {
        Member alice = register("Alice", "alice@mail.com", MembershipType.STUDENT);
        Course course = createCourse(5, LocalTime.of(10, 0));
        facade.bookCourse(alice.getId(), course.getId());

        assertThrows(DuplicateEntityException.class, () -> facade.bookCourse(alice.getId(), course.getId()));
    }

    @Test
    void scheduleChangeNotifiesBookedMembers() {
        Member alice = register("Alice", "alice@mail.com", MembershipType.STUDENT);
        Course course = createCourse(5, LocalTime.of(10, 0));
        facade.bookCourse(alice.getId(), course.getId());

        context.getCourseService().reschedule(course.getId(), TestFixtures.TODAY.plusDays(4), LocalTime.of(11, 0),
                LocalTime.of(12, 0));

        long scheduleNotifications = context.getNotificationService().getHistoryForMember(alice.getId()).stream()
                .filter(n -> n.event() == NotificationEvent.COURSE_SCHEDULE_CHANGED).count();
        assertEquals(3, scheduleNotifications);
    }

    @Test
    void memberWithActiveReservationCannotBeDeleted() {
        Member alice = register("Alice", "alice@mail.com", MembershipType.STUDENT);
        Course course = createCourse(5, LocalTime.of(10, 0));
        BookingResult booking = facade.bookCourse(alice.getId(), course.getId());

        assertThrows(BusinessRuleException.class, () -> context.getMemberService().delete(alice.getId()));

        facade.cancelReservation(booking.reservation().getId());
        context.getMemberService().delete(alice.getId());
        assertTrue(context.getMemberService().findAll().isEmpty());
    }

    @Test
    void dynamicPriceDependsOnMemberAndCourseTime() {
        Member premium = register("Chloe", "chloe@mail.com", MembershipType.PREMIUM);
        Course offPeak = createCourse(5, LocalTime.of(14, 0));
        assertEquals(9.6, facade.calculatePriceForMember(premium.getId(), offPeak.getId()).finalPrice(), 0.001);
    }
}
