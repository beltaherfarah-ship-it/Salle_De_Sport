package com.gym.factory;

import com.gym.decorator.MembershipDecorator;
import com.gym.enums.MembershipType;
import com.gym.interfaces.Membership;
import com.gym.model.PremiumMembership;
import com.gym.model.StandardMembership;
import com.gym.model.StudentMembership;
import com.gym.util.PricingConfig;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Factory Method pattern tests.
 */
class MembershipFactoryTest {

    private final PricingConfig config = PricingConfig.defaults();

    @Test
    void studentFactoryCreatesStudentMembership() {
        MembershipFactory factory = new StudentMembershipFactory(config);
        Membership membership = factory.createMembership();

        assertInstanceOf(StudentMembership.class, membership);
        assertEquals(MembershipType.STUDENT, membership.getType());
        assertEquals(MembershipType.STUDENT, factory.getType());
        assertEquals(25.0, membership.getMonthlyPrice());
        assertEquals(6, membership.getDurationMonths());
        assertEquals(150.0, membership.getTotalPrice());
        assertTrue(membership.getConditions().contains("Valid student card required"));
    }

    @Test
    void standardFactoryCreatesStandardMembership() {
        Membership membership = new StandardMembershipFactory(config).createMembership();

        assertInstanceOf(StandardMembership.class, membership);
        assertEquals(MembershipType.STANDARD, membership.getType());
        assertEquals(40.0, membership.getMonthlyPrice());
        assertEquals(12, membership.getDurationMonths());
        assertEquals(3, membership.getBenefits().size());
    }

    @Test
    void premiumFactoryCreatesPremiumMembershipWithExtraBenefits() {
        PremiumMembershipFactory factory = new PremiumMembershipFactory(config);
        Membership premium = factory.createMembership();
        Membership basic = factory.createBasicMembership();

        assertInstanceOf(MembershipDecorator.class, premium, "Premium is decorated with extra benefits");
        assertInstanceOf(PremiumMembership.class, basic);
        assertEquals(MembershipType.PREMIUM, premium.getType());
        assertEquals(85.0, premium.getMonthlyPrice()); // 60 + 15 coaching + 10 spa
        assertEquals(basic.getBenefits().size() + 2, premium.getBenefits().size());
    }

    @Test
    void factoryUsesConfiguredPrices() {
        PricingConfig cheap = new PricingConfig(java.util.Map.of(
                MembershipType.STUDENT, 10.0, MembershipType.STANDARD, 20.0, MembershipType.PREMIUM, 30.0),
                1, 1, 1, 5, 0.1, 0.1, 0.1, List.of());
        assertEquals(10.0, new StudentMembershipFactory(cheap).createMembership().getMonthlyPrice());
        assertEquals(32.0, new PremiumMembershipFactory(cheap).createMembership().getMonthlyPrice());
    }

    @Test
    void providerReturnsTheFactoryOfEachType() {
        MembershipFactory student = new StudentMembershipFactory(config);
        MembershipFactory standard = new StandardMembershipFactory(config);
        MembershipFactory premium = new PremiumMembershipFactory(config);
        MembershipFactoryProvider provider = new MembershipFactoryProvider(List.of(student, standard, premium));

        assertSame(student, provider.forType(MembershipType.STUDENT));
        assertSame(standard, provider.forType(MembershipType.STANDARD));
        assertSame(premium, provider.forType(MembershipType.PREMIUM));
        assertEquals(3, provider.all().size());
    }

    @Test
    void providerRejectsUnknownType() {
        MembershipFactoryProvider provider = new MembershipFactoryProvider(List.of(new StudentMembershipFactory(config)));
        assertThrows(IllegalArgumentException.class, () -> provider.forType(MembershipType.PREMIUM));
    }
}
