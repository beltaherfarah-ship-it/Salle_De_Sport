package com.gym.service;

import com.gym.TestFixtures;
import com.gym.enums.MembershipType;
import com.gym.enums.NotificationEvent;
import com.gym.enums.ReservationStatus;
import com.gym.enums.TimePeriod;
import com.gym.exception.BusinessRuleException;
import com.gym.exception.DuplicateEntityException;
import com.gym.exception.EntityNotFoundException;
import com.gym.exception.InvalidMembershipException;
import com.gym.exception.InvalidStateTransitionException;
import com.gym.interfaces.EventPublisher;
import com.gym.interfaces.MembershipChecker;
import com.gym.model.Course;
import com.gym.model.GymEvent;
import com.gym.model.Member;
import com.gym.model.Reservation;
import com.gym.repository.CourseRepository;
import com.gym.repository.MemberRepository;
import com.gym.repository.ReservationRepository;
import com.gym.strategy.PremiumPricingStrategy;
import com.gym.strategy.StandardPricingStrategy;
import com.gym.strategy.StudentPricingStrategy;
import com.gym.util.PricingConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests of ReservationService (repositories mocked, real pricing strategies).
 */
class ReservationServiceTest {

    private ReservationRepository reservationRepository;
    private MemberRepository memberRepository;
    private CourseRepository courseRepository;
    private MembershipChecker membershipChecker;
    private EventPublisher publisher;
    private ReservationService service;

    private final Member student = TestFixtures.member(1, MembershipType.STUDENT);
    private final Course peakCourse = TestFixtures.course(10, LocalTime.of(18, 0), 10, 5);

    @BeforeEach
    void setUp() {
        reservationRepository = mock(ReservationRepository.class);
        memberRepository = mock(MemberRepository.class);
        courseRepository = mock(CourseRepository.class);
        membershipChecker = mock(MembershipChecker.class);
        publisher = mock(EventPublisher.class);
        PricingConfig config = PricingConfig.defaults();
        PricingService pricing = new PricingService(List.of(new StudentPricingStrategy(config),
                new StandardPricingStrategy(config), new PremiumPricingStrategy(config)),
                new PeakHoursPolicy(config), config);
        service = new ReservationService(reservationRepository, memberRepository, courseRepository,
                membershipChecker, pricing, publisher, TestFixtures.CLOCK);

        when(memberRepository.findById(1)).thenReturn(Optional.of(student));
        when(courseRepository.findById(10)).thenReturn(Optional.of(peakCourse));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(100);
            return r;
        });
    }

    @Test
    void successfulReservation() {
        Reservation reservation = service.create(1, 10);

        assertEquals(100, reservation.getId());
        assertEquals(ReservationStatus.PENDING, reservation.getStatus());
        assertEquals(7.0, reservation.getPrice(), 0.001);        // student + peak
        assertEquals(TimePeriod.PEAK, reservation.getTimePeriod());
        verify(membershipChecker).checkCanBook(student);
        verify(publisher, never()).publish(any());
    }

    @Test
    void fullCourseIsRejected() {
        when(courseRepository.findById(10)).thenReturn(Optional.of(TestFixtures.course(10, LocalTime.of(18, 0), 10, 0)));

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> service.create(1, 10));
        assertEquals("The course 'Yoga' is full.", e.getMessage());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void duplicateReservationIsRejected() {
        when(reservationRepository.existsActive(1, 10)).thenReturn(true);

        assertThrows(DuplicateEntityException.class, () -> service.create(1, 10));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void invalidMembershipIsRejected() {
        doThrow(new InvalidMembershipException("expired")).when(membershipChecker).checkCanBook(student);

        assertThrows(InvalidMembershipException.class, () -> service.create(1, 10));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void pastCourseIsRejected() {
        Course past = new Course(10, "Yoga", "", "Sophie", TestFixtures.TODAY.minusDays(1), LocalTime.of(18, 0),
                LocalTime.of(19, 0), 10, 5);
        when(courseRepository.findById(10)).thenReturn(Optional.of(past));
        assertThrows(BusinessRuleException.class, () -> service.create(1, 10));
    }

    @Test
    void unknownMemberOrCourseIsRejected() {
        assertThrows(EntityNotFoundException.class, () -> service.create(2, 10));
        assertThrows(EntityNotFoundException.class, () -> service.create(1, 11));
    }

    @Test
    void confirmationTakesOnePlaceAndNotifies() {
        Reservation pending = TestFixtures.reservation(100, 1, 10, ReservationStatus.PENDING);
        when(reservationRepository.findById(100)).thenReturn(Optional.of(pending));

        Reservation confirmed = service.confirm(100);

        assertEquals(ReservationStatus.CONFIRMED, confirmed.getStatus());
        verify(reservationRepository).updateStatusAndCapacity(pending, -1);
        ArgumentCaptor<GymEvent> event = ArgumentCaptor.forClass(GymEvent.class);
        verify(publisher).publish(event.capture());
        assertEquals(NotificationEvent.RESERVATION_CONFIRMED, event.getValue().type());
    }

    @Test
    void confirmingTwiceIsAnInvalidTransition() {
        when(reservationRepository.findById(100))
                .thenReturn(Optional.of(TestFixtures.reservation(100, 1, 10, ReservationStatus.CONFIRMED)));

        assertThrows(InvalidStateTransitionException.class, () -> service.confirm(100));
        verify(reservationRepository, never()).updateStatusAndCapacity(any(), anyInt());
        verify(publisher, never()).publish(any());
    }

    @Test
    void confirmationFailsWhenCourseBecameFull() {
        Reservation pending = TestFixtures.reservation(100, 1, 10, ReservationStatus.PENDING);
        when(reservationRepository.findById(100)).thenReturn(Optional.of(pending));
        doThrow(new BusinessRuleException("The course is full: no place available."))
                .when(reservationRepository).updateStatusAndCapacity(any(), anyInt());

        assertThrows(BusinessRuleException.class, () -> service.confirm(100));
        verify(publisher, never()).publish(any());
    }

    @Test
    void confirmationRequiresValidMembership() {
        when(reservationRepository.findById(100))
                .thenReturn(Optional.of(TestFixtures.reservation(100, 1, 10, ReservationStatus.PENDING)));
        doThrow(new InvalidMembershipException("suspended")).when(membershipChecker).checkCanBook(student);

        assertThrows(InvalidMembershipException.class, () -> service.confirm(100));
        verify(reservationRepository, never()).updateStatusAndCapacity(any(), anyInt());
    }

    @Test
    void cancellationOfConfirmedReservationReleasesAPlace() {
        Reservation confirmed = TestFixtures.reservation(100, 1, 10, ReservationStatus.CONFIRMED);
        when(reservationRepository.findById(100)).thenReturn(Optional.of(confirmed));

        Reservation cancelled = service.cancel(100);

        assertEquals(ReservationStatus.CANCELLED, cancelled.getStatus());
        verify(reservationRepository).updateStatusAndCapacity(confirmed, 1);
        ArgumentCaptor<GymEvent> event = ArgumentCaptor.forClass(GymEvent.class);
        verify(publisher).publish(event.capture());
        assertEquals(NotificationEvent.RESERVATION_CANCELLED, event.getValue().type());
    }

    @Test
    void cancellationOfPendingReservationDoesNotChangeCapacity() {
        Reservation pending = TestFixtures.reservation(100, 1, 10, ReservationStatus.PENDING);
        when(reservationRepository.findById(100)).thenReturn(Optional.of(pending));

        service.cancel(100);

        verify(reservationRepository).updateStatusAndCapacity(pending, 0);
    }

    @Test
    void cancellingTwiceIsAnInvalidTransition() {
        when(reservationRepository.findById(100))
                .thenReturn(Optional.of(TestFixtures.reservation(100, 1, 10, ReservationStatus.CANCELLED)));

        assertThrows(InvalidStateTransitionException.class, () -> service.cancel(100));
        verify(publisher, never()).publish(any());
    }

    @Test
    void queriesDelegateToRepository() {
        when(reservationRepository.findAllDetails()).thenReturn(List.of());
        when(reservationRepository.findActiveDetails()).thenReturn(List.of());
        when(reservationRepository.findDetailsByMemberId(1)).thenReturn(List.of());

        assertEquals(0, service.findAll().size());
        assertEquals(0, service.findActive().size());
        assertEquals(0, service.getHistory(1).size());
        assertSame(peakCourse, service.checkAvailability(10));
        assertThrows(EntityNotFoundException.class, () -> service.getHistory(2));
        assertThrows(EntityNotFoundException.class, () -> service.findById(555));
    }
}
