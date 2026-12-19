package com.gym.facade;

import com.gym.TestFixtures;
import com.gym.enums.MembershipType;
import com.gym.enums.ReservationStatus;
import com.gym.enums.TimePeriod;
import com.gym.exception.BusinessRuleException;
import com.gym.interfaces.Membership;
import com.gym.model.Course;
import com.gym.model.Member;
import com.gym.model.MembershipSubscription;
import com.gym.model.PremiumMembership;
import com.gym.model.PriceQuote;
import com.gym.model.Reservation;
import com.gym.service.CourseService;
import com.gym.service.MemberService;
import com.gym.service.MembershipService;
import com.gym.service.PricingService;
import com.gym.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Facade pattern tests: every service is mocked, we only check the coordination.
 */
class GymFacadeTest {

    private MemberService memberService;
    private MembershipService membershipService;
    private CourseService courseService;
    private ReservationService reservationService;
    private PricingService pricingService;
    private GymFacade facade;

    private final PriceQuote quote = new PriceQuote(MembershipType.PREMIUM, TimePeriod.PEAK, 10, 12,
            List.of("explanation"), "PremiumPricingStrategy");

    @BeforeEach
    void setUp() {
        memberService = mock(MemberService.class);
        membershipService = mock(MembershipService.class);
        courseService = mock(CourseService.class);
        reservationService = mock(ReservationService.class);
        pricingService = mock(PricingService.class);
        facade = new GymFacade(memberService, membershipService, courseService, reservationService, pricingService);
    }

    @Test
    void memberRegistrationWorkflow() {
        Membership membership = new PremiumMembership(60);
        Member member = TestFixtures.member(9, MembershipType.PREMIUM);
        MembershipSubscription subscription = MembershipSubscription.of(membership, 9, TestFixtures.TODAY);
        when(membershipService.createMembership(MembershipType.PREMIUM, true)).thenReturn(membership);
        when(memberService.register("Alice", "Martin", "a@mail.com", "0612345678", MembershipType.PREMIUM))
                .thenReturn(member);
        when(membershipService.subscribe(9, membership)).thenReturn(subscription);

        RegistrationResult result = facade.registerMember("Alice", "Martin", "a@mail.com", "0612345678",
                MembershipType.PREMIUM, true);

        assertSame(member, result.member());
        assertSame(membership, result.membership());
        assertSame(subscription, result.subscription());
        InOrder order = inOrder(membershipService, memberService);
        order.verify(membershipService).createMembership(MembershipType.PREMIUM, true);
        order.verify(memberService).register("Alice", "Martin", "a@mail.com", "0612345678", MembershipType.PREMIUM);
        order.verify(membershipService).subscribe(9, membership);
    }

    @Test
    void registrationStopsWhenMembershipOptionIsInvalid() {
        when(membershipService.createMembership(MembershipType.STUDENT, true))
                .thenThrow(new BusinessRuleException("Nutrition plan only for Premium"));

        assertThrows(BusinessRuleException.class, () -> facade.registerMember("Alice", "Martin", "a@mail.com",
                "0612345678", MembershipType.STUDENT, true));
        verify(memberService, never()).register(anyString(), anyString(), anyString(), anyString(), any());
    }

    @Test
    void bookingWorkflow() {
        Member member = TestFixtures.member(1, MembershipType.PREMIUM);
        Course course = TestFixtures.course(10, LocalTime.of(18, 0), 10, 5);
        Reservation pending = TestFixtures.reservation(7, 1, 10, ReservationStatus.PENDING);
        Reservation confirmed = TestFixtures.reservation(7, 1, 10, ReservationStatus.CONFIRMED);
        when(memberService.findById(1)).thenReturn(member);
        when(courseService.findById(10)).thenReturn(course);
        when(pricingService.quoteForCourse(MembershipType.PREMIUM, course)).thenReturn(quote);
        when(reservationService.create(1, 10)).thenReturn(pending);
        when(reservationService.confirm(7)).thenReturn(confirmed);

        BookingResult result = facade.bookCourse(1, 10);

        assertSame(confirmed, result.reservation());
        assertSame(course, result.course());
        assertSame(quote, result.quote());
        InOrder order = inOrder(reservationService);
        order.verify(reservationService).create(1, 10);
        order.verify(reservationService).confirm(7);
    }

    @Test
    void bookingIsNotConfirmedWhenCreationFails() {
        when(memberService.findById(1)).thenReturn(TestFixtures.member(1, MembershipType.STUDENT));
        when(courseService.findById(10)).thenReturn(TestFixtures.course(10, LocalTime.of(18, 0), 10, 0));
        when(reservationService.create(1, 10)).thenThrow(new BusinessRuleException("full"));

        assertThrows(BusinessRuleException.class, () -> facade.bookCourse(1, 10));
        verify(reservationService, never()).confirm(anyInt());
    }

    @Test
    void cancellationWorkflow() {
        Reservation cancelled = TestFixtures.reservation(7, 1, 10, ReservationStatus.CANCELLED);
        when(reservationService.cancel(7)).thenReturn(cancelled);

        assertSame(cancelled, facade.cancelReservation(7));
        verify(reservationService).cancel(7);
    }

    @Test
    void pricingWorkflow() {
        Member member = TestFixtures.member(1, MembershipType.PREMIUM);
        Course course = TestFixtures.course(10, LocalTime.of(18, 0), 10, 5);
        when(pricingService.quote(MembershipType.PREMIUM, TimePeriod.PEAK)).thenReturn(quote);
        when(memberService.findById(1)).thenReturn(member);
        when(courseService.findById(10)).thenReturn(course);
        when(pricingService.quoteForCourse(MembershipType.PREMIUM, course)).thenReturn(quote);

        assertEquals(12.0, facade.calculatePrice(MembershipType.PREMIUM, TimePeriod.PEAK).finalPrice());
        assertSame(quote, facade.calculatePriceForMember(1, 10));
    }

    @Test
    void membershipChangeWorkflow() {
        MembershipSubscription subscription = MembershipSubscription.of(new PremiumMembership(60), 1, TestFixtures.TODAY);
        when(membershipService.changeMembership(1, MembershipType.PREMIUM, false)).thenReturn(subscription);
        assertSame(subscription, facade.changeMembership(1, MembershipType.PREMIUM, false));
    }
}
