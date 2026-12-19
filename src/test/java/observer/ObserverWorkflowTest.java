package com.gym.observer;

import com.gym.TestFixtures;
import com.gym.enums.MembershipType;
import com.gym.enums.NotificationChannel;
import com.gym.enums.NotificationEvent;
import com.gym.enums.ReservationStatus;
import com.gym.exception.DuplicateEntityException;
import com.gym.exception.InvalidStateTransitionException;
import com.gym.interfaces.MembershipChecker;
import com.gym.model.Member;
import com.gym.model.Notification;
import com.gym.repository.CourseRepository;
import com.gym.repository.MemberRepository;
import com.gym.repository.ReservationRepository;
import com.gym.service.MemberService;
import com.gym.service.MemberValidator;
import com.gym.service.PeakHoursPolicy;
import com.gym.service.PricingService;
import com.gym.service.ReservationService;
import com.gym.strategy.PremiumPricingStrategy;
import com.gym.strategy.StandardPricingStrategy;
import com.gym.strategy.StudentPricingStrategy;
import com.gym.util.PricingConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Observer pattern in real workflows: services publish to a real NotificationCenter
 * with the three real observers; only the repositories are mocked.
 */
class ObserverWorkflowTest {

    private final List<Notification> sent = new ArrayList<>();
    private MemberRepository memberRepository;
    private ReservationRepository reservationRepository;
    private MemberService memberService;
    private ReservationService reservationService;

    @BeforeEach
    void setUp() {
        NotificationCenter center = new NotificationCenter(message -> { });
        NotificationMessageFormatter formatter = new NotificationMessageFormatter();
        center.subscribe(new EmailNotificationObserver(this::record, formatter, line -> { }));
        center.subscribe(new SmsNotificationObserver(this::record, formatter, line -> { }));
        center.subscribe(new InternalNotificationObserver(this::record, formatter, line -> { }));

        memberRepository = mock(MemberRepository.class);
        reservationRepository = mock(ReservationRepository.class);
        CourseRepository courseRepository = mock(CourseRepository.class);
        when(memberRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(memberRepository.save(any(Member.class))).thenAnswer(invocation -> {
            Member m = invocation.getArgument(0);
            m.setId(1);
            return m;
        });
        when(memberRepository.findById(1)).thenReturn(Optional.of(TestFixtures.member(1, MembershipType.STANDARD)));
        when(courseRepository.findById(10)).thenReturn(Optional.of(TestFixtures.course(10, LocalTime.of(18, 0), 10, 5)));

        PricingConfig config = PricingConfig.defaults();
        PricingService pricing = new PricingService(List.of(new StudentPricingStrategy(config),
                new StandardPricingStrategy(config), new PremiumPricingStrategy(config)),
                new PeakHoursPolicy(config), config);
        MembershipChecker alwaysValid = member -> { };

        memberService = new MemberService(memberRepository, reservationRepository, new MemberValidator(), center,
                TestFixtures.CLOCK);
        reservationService = new ReservationService(reservationRepository, memberRepository, courseRepository,
                alwaysValid, pricing, center, TestFixtures.CLOCK);
    }

    private Notification record(Notification notification) {
        sent.add(notification);
        return notification;
    }

    @Test
    void notificationAfterRegistration() {
        memberService.register("Alice", "Martin", "alice@mail.com", "0612345678", MembershipType.STUDENT);

        assertEquals(3, sent.size());
        assertTrue(sent.stream().allMatch(n -> n.event() == NotificationEvent.MEMBER_REGISTERED));
    }

    @Test
    void notificationAfterConfirmation() {
        when(reservationRepository.findById(5))
                .thenReturn(Optional.of(TestFixtures.reservation(5, 1, 10, ReservationStatus.PENDING)));

        reservationService.confirm(5);

        assertEquals(3, sent.size());
        assertTrue(sent.stream().allMatch(n -> n.event() == NotificationEvent.RESERVATION_CONFIRMED));
    }

    @Test
    void notificationAfterCancellation() {
        when(reservationRepository.findById(5))
                .thenReturn(Optional.of(TestFixtures.reservation(5, 1, 10, ReservationStatus.CONFIRMED)));

        reservationService.cancel(5);

        assertEquals(3, sent.size());
        assertTrue(sent.stream().allMatch(n -> n.event() == NotificationEvent.RESERVATION_CANCELLED));
    }

    @Test
    void multipleObserversReceiveTheSameEvent() {
        memberService.register("Alice", "Martin", "alice@mail.com", "0612345678", MembershipType.STUDENT);

        assertEquals(List.of(NotificationChannel.EMAIL, NotificationChannel.SMS, NotificationChannel.INTERNAL),
                sent.stream().map(Notification::channel).toList());
        assertEquals("alice@mail.com", sent.get(0).recipient());
        assertEquals("0612345678", sent.get(1).recipient());
    }

    @Test
    void noNotificationAfterFailedOperations() {
        when(memberRepository.findByEmail("taken@mail.com"))
                .thenReturn(Optional.of(TestFixtures.member(2, MembershipType.STUDENT)));
        when(reservationRepository.findById(6))
                .thenReturn(Optional.of(TestFixtures.reservation(6, 1, 10, ReservationStatus.CANCELLED)));

        assertThrows(DuplicateEntityException.class, () -> memberService.register("Bob", "Smith", "taken@mail.com",
                "0612345678", MembershipType.STUDENT));
        assertThrows(InvalidStateTransitionException.class, () -> reservationService.confirm(6));
        assertThrows(InvalidStateTransitionException.class, () -> reservationService.cancel(6));

        assertTrue(sent.isEmpty());
    }
}
