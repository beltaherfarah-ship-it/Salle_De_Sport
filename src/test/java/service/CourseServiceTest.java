package com.gym.service;

import com.gym.TestFixtures;
import com.gym.enums.MembershipType;
import com.gym.enums.NotificationEvent;
import com.gym.enums.ReservationStatus;
import com.gym.exception.BusinessRuleException;
import com.gym.exception.ValidationException;
import com.gym.interfaces.EventPublisher;
import com.gym.model.Course;
import com.gym.model.GymEvent;
import com.gym.repository.CourseRepository;
import com.gym.repository.MemberRepository;
import com.gym.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CourseServiceTest {

    private CourseRepository courseRepository;
    private ReservationRepository reservationRepository;
    private MemberRepository memberRepository;
    private EventPublisher publisher;
    private CourseService service;

    private final LocalDate inTwoDays = TestFixtures.TODAY.plusDays(2);

    @BeforeEach
    void setUp() {
        courseRepository = mock(CourseRepository.class);
        reservationRepository = mock(ReservationRepository.class);
        memberRepository = mock(MemberRepository.class);
        publisher = mock(EventPublisher.class);
        service = new CourseService(courseRepository, reservationRepository, memberRepository,
                new CourseValidator(), publisher, TestFixtures.CLOCK);

        when(courseRepository.findByCoachAndDate(anyString(), any(LocalDate.class))).thenReturn(List.of());
        when(courseRepository.save(any(Course.class))).thenAnswer(invocation -> {
            Course c = invocation.getArgument(0);
            c.setId(3);
            return c;
        });
    }

    @Test
    void courseIsCreatedWithAllPlacesAvailable() {
        Course course = service.create(" Pilates ", null, "Sophie", inTwoDays, LocalTime.of(10, 0),
                LocalTime.of(11, 0), 12);
        assertEquals(3, course.getId());
        assertEquals("Pilates", course.getName());
        assertEquals("", course.getDescription());
        assertEquals(12, course.getAvailablePlaces());
    }

    @Test
    void invalidScheduleIsRejected() {
        assertThrows(ValidationException.class, () -> service.create("Pilates", "", "Sophie", inTwoDays,
                LocalTime.of(11, 0), LocalTime.of(10, 0), 12));
        verify(courseRepository, never()).save(any());
    }

    @Test
    void invalidCapacityIsRejected() {
        assertThrows(ValidationException.class, () -> service.create("Pilates", "", "Sophie", inTwoDays,
                LocalTime.of(10, 0), LocalTime.of(11, 0), 0));
    }

    @Test
    void courseInThePastIsRejected() {
        assertThrows(ValidationException.class, () -> service.create("Pilates", "", "Sophie",
                TestFixtures.TODAY.minusDays(1), LocalTime.of(10, 0), LocalTime.of(11, 0), 12));
    }

    @Test
    void coachCannotTeachTwoCoursesAtTheSameTime() {
        Course existing = new Course(1, "Yoga", "", "Sophie", inTwoDays, LocalTime.of(10, 30), LocalTime.of(11, 30), 10, 10);
        when(courseRepository.findByCoachAndDate("Sophie", inTwoDays)).thenReturn(List.of(existing));

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> service.create("Pilates", "",
                "Sophie", inTwoDays, LocalTime.of(10, 0), LocalTime.of(11, 0), 12));
        assertTrue(e.getMessage().startsWith("Schedule conflict"));
    }

    @Test
    void scheduleModificationNotifiesMembersWithActiveReservations() {
        Course course = TestFixtures.course(10, LocalTime.of(10, 0), 10, 8);
        when(courseRepository.findById(10)).thenReturn(Optional.of(course));
        when(reservationRepository.findByCourseId(10)).thenReturn(List.of(
                TestFixtures.reservation(1, 1, 10, ReservationStatus.CONFIRMED),
                TestFixtures.reservation(2, 2, 10, ReservationStatus.CANCELLED),
                TestFixtures.reservation(3, 3, 10, ReservationStatus.PENDING)));
        when(memberRepository.findById(1)).thenReturn(Optional.of(TestFixtures.member(1, MembershipType.STUDENT)));
        when(memberRepository.findById(3)).thenReturn(Optional.of(TestFixtures.member(3, MembershipType.PREMIUM)));

        service.reschedule(10, inTwoDays.plusDays(1), LocalTime.of(14, 0), LocalTime.of(15, 0));

        verify(courseRepository).update(course);
        ArgumentCaptor<GymEvent> events = ArgumentCaptor.forClass(GymEvent.class);
        verify(publisher, times(2)).publish(events.capture());
        events.getAllValues().forEach(e -> assertEquals(NotificationEvent.COURSE_SCHEDULE_CHANGED, e.type()));
        assertTrue(events.getValue().details().contains("14:00-15:00"));
    }

    @Test
    void capacityCannotBeLowerThanBookedPlaces() {
        when(courseRepository.findById(10)).thenReturn(Optional.of(TestFixtures.course(10, LocalTime.of(10, 0), 10, 4)));
        assertThrows(BusinessRuleException.class, () -> service.updateDetails(10, "Yoga", "", 5));
        verify(courseRepository, never()).update(any());
    }

    @Test
    void detailsAreUpdated() {
        Course course = TestFixtures.course(10, LocalTime.of(10, 0), 10, 4);
        when(courseRepository.findById(10)).thenReturn(Optional.of(course));

        Course updated = service.updateDetails(10, "Yoga Flow", "New description", 20);

        assertEquals("Yoga Flow", updated.getName());
        assertEquals(14, updated.getAvailablePlaces());
        verify(courseRepository).update(course);
    }

    @Test
    void coachIsAssigned() {
        Course course = TestFixtures.course(10, LocalTime.of(10, 0), 10, 10);
        when(courseRepository.findById(10)).thenReturn(Optional.of(course));
        assertEquals("Marc", service.assignCoach(10, " Marc ").getCoach());
        assertThrows(ValidationException.class, () -> service.assignCoach(10, " "));
    }

    @Test
    void courseWithActiveReservationsCannotBeDeleted() {
        when(courseRepository.findById(10)).thenReturn(Optional.of(TestFixtures.course(10, LocalTime.of(10, 0), 10, 9)));
        when(reservationRepository.countActiveByCourseId(10)).thenReturn(1);

        assertThrows(BusinessRuleException.class, () -> service.delete(10));
        verify(courseRepository, never()).deleteById(anyInt());
    }

    @Test
    void courseWithoutReservationIsDeleted() {
        when(courseRepository.findById(10)).thenReturn(Optional.of(TestFixtures.course(10, LocalTime.of(10, 0), 10, 10)));
        service.delete(10);
        verify(courseRepository).deleteById(10);
    }

    @Test
    void searchAndAvailability() {
        when(courseRepository.search("yoga")).thenReturn(List.of(TestFixtures.course(1, LocalTime.of(9, 0), 5, 5)));
        when(courseRepository.findAvailableFrom(TestFixtures.TODAY)).thenReturn(List.of());
        when(courseRepository.findAll()).thenReturn(List.of());

        assertEquals(1, service.search("yoga").size());
        assertEquals(0, service.findAvailable().size());
        assertEquals(0, service.findAll().size());
        assertThrows(ValidationException.class, () -> service.search(""));
    }
}
