package com.gym.service;

import com.gym.TestFixtures;
import com.gym.decorator.NutritionPlanDecorator;
import com.gym.enums.MemberStatus;
import com.gym.enums.MembershipType;
import com.gym.exception.BusinessRuleException;
import com.gym.exception.EntityNotFoundException;
import com.gym.exception.InvalidMembershipException;
import com.gym.factory.MembershipFactoryProvider;
import com.gym.factory.PremiumMembershipFactory;
import com.gym.factory.StandardMembershipFactory;
import com.gym.factory.StudentMembershipFactory;
import com.gym.interfaces.Membership;
import com.gym.model.Member;
import com.gym.model.MembershipSubscription;
import com.gym.model.PremiumMembership;
import com.gym.model.StudentMembership;
import com.gym.repository.MemberRepository;
import com.gym.repository.MembershipRepository;
import com.gym.util.PricingConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MembershipServiceTest {

    private MembershipRepository membershipRepository;
    private MemberRepository memberRepository;
    private MembershipService service;
    private final Member member = TestFixtures.member(1, MembershipType.STANDARD);

    @BeforeEach
    void setUp() {
        PricingConfig config = PricingConfig.defaults();
        MembershipFactoryProvider factories = new MembershipFactoryProvider(List.of(
                new StudentMembershipFactory(config), new StandardMembershipFactory(config),
                new PremiumMembershipFactory(config)));
        membershipRepository = mock(MembershipRepository.class);
        memberRepository = mock(MemberRepository.class);
        service = new MembershipService(factories, membershipRepository, memberRepository, config, TestFixtures.CLOCK);

        when(memberRepository.findById(1)).thenReturn(Optional.of(member));
        when(membershipRepository.subscribe(any(MembershipSubscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private MembershipSubscription subscription(LocalDate start, LocalDate end) {
        return new MembershipSubscription(1, 1, MembershipType.STANDARD, "d", 40, 12, List.of("b"), start, end, true);
    }

    @Test
    void catalogContainsTheThreeOffers() {
        assertEquals(3, service.getCatalog().size());
    }

    @Test
    void membershipIsCreatedByTheFactoryOfItsType() {
        assertInstanceOf(StudentMembership.class, service.createMembership(MembershipType.STUDENT, false));
        assertInstanceOf(PremiumMembership.class, service.createBasicPremiumMembership());
    }

    @Test
    void nutritionPlanIsAddedWithADecorator() {
        Membership membership = service.createMembership(MembershipType.PREMIUM, true);
        assertInstanceOf(NutritionPlanDecorator.class, membership);
        assertEquals(93.0, membership.getMonthlyPrice());
    }

    @Test
    void nutritionPlanIsOnlyForPremium() {
        assertThrows(BusinessRuleException.class, () -> service.createMembership(MembershipType.STANDARD, true));
    }

    @Test
    void subscriptionStartsTodayForTheWholeDuration() {
        MembershipSubscription s = service.changeMembership(1, MembershipType.PREMIUM, false);
        assertEquals(TestFixtures.TODAY, s.getStartDate());
        assertEquals(TestFixtures.TODAY.plusMonths(12), s.getEndDate());
        assertEquals(85.0, s.getMonthlyPrice());
        assertTrue(s.isActive());
    }

    @Test
    void unknownMemberIsRejected() {
        assertThrows(EntityNotFoundException.class, () -> service.changeMembership(2, MembershipType.STUDENT, false));
        assertThrows(EntityNotFoundException.class, () -> service.getHistory(2));
        assertThrows(EntityNotFoundException.class, () -> service.findActiveMembership(2));
    }

    @Test
    void activeMemberWithValidMembershipCanBook() {
        when(membershipRepository.findActiveByMemberId(1))
                .thenReturn(Optional.of(subscription(TestFixtures.TODAY.minusMonths(1), TestFixtures.TODAY.plusMonths(11))));
        assertDoesNotThrow(() -> service.checkCanBook(member));
    }

    @Test
    void suspendedMemberCannotBook() {
        Member suspended = member.copy();
        suspended.setStatus(MemberStatus.SUSPENDED);
        assertThrows(InvalidMembershipException.class, () -> service.checkCanBook(suspended));
    }

    @Test
    void memberWithoutMembershipCannotBook() {
        when(membershipRepository.findActiveByMemberId(1)).thenReturn(Optional.empty());
        assertThrows(InvalidMembershipException.class, () -> service.checkCanBook(member));
    }

    @Test
    void expiredMembershipCannotBook() {
        when(membershipRepository.findActiveByMemberId(1))
                .thenReturn(Optional.of(subscription(TestFixtures.TODAY.minusMonths(13), TestFixtures.TODAY.minusMonths(1))));
        InvalidMembershipException e = assertThrows(InvalidMembershipException.class, () -> service.checkCanBook(member));
        assertTrue(e.getMessage().contains("not valid today"));
    }

    @Test
    void historyAndActiveMembershipAreRead() {
        MembershipSubscription s = subscription(TestFixtures.TODAY, TestFixtures.TODAY.plusMonths(12));
        when(membershipRepository.findByMemberId(1)).thenReturn(List.of(s));
        when(membershipRepository.findActiveByMemberId(1)).thenReturn(Optional.of(s));

        assertEquals(1, service.getHistory(1).size());
        assertTrue(service.findActiveMembership(1).isPresent());
    }
}
