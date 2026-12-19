package com.gym.decorator;

import com.gym.enums.MembershipType;
import com.gym.interfaces.Membership;
import com.gym.model.PremiumMembership;
import com.gym.model.StandardMembership;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Decorator pattern tests.
 */
class MembershipDecoratorTest {

    @Test
    void basicPremiumMembershipHasOnlyItsOwnBenefits() {
        Membership basic = new PremiumMembership(60.0);
        assertEquals(60.0, basic.getMonthlyPrice());
        assertEquals(List.of("Unlimited 24/7 access", "Access to all group courses", "Priority booking",
                "One free guest pass per month"), basic.getBenefits());
    }

    @Test
    void decoratorAddsBenefitAndPriceWithoutModifyingOriginal() {
        Membership basic = new PremiumMembership(60.0);
        Membership decorated = new PersonalCoachingDecorator(basic, 15.0);

        assertEquals(75.0, decorated.getMonthlyPrice());
        assertEquals(5, decorated.getBenefits().size());
        assertTrue(decorated.getBenefits().get(4).startsWith("Personal coaching"));
        assertTrue(decorated.getDescription().endsWith("+ Personal coaching (2 sessions per month)"));
        // the wrapped object is unchanged
        assertEquals(60.0, basic.getMonthlyPrice());
        assertEquals(4, basic.getBenefits().size());
        assertSame(basic, ((MembershipDecorator) decorated).getWrapped());
    }

    @Test
    void decoratorsCanBeCombined() {
        Membership combined = new NutritionPlanDecorator(
                new SpaAccessDecorator(
                        new PersonalCoachingDecorator(new PremiumMembership(60.0), 15.0), 10.0), 8.0);

        assertEquals(93.0, combined.getMonthlyPrice());
        assertEquals(7, combined.getBenefits().size());
        assertEquals(MembershipType.PREMIUM, combined.getType());
        assertEquals("Premium Membership", combined.getName());
        assertEquals(12, combined.getDurationMonths());
        assertEquals(1116.0, combined.getTotalPrice());
        assertTrue(combined.getConditions().contains("Initial health questionnaire required for the nutrition plan"));
        assertEquals(8.0, ((MembershipDecorator) combined).getExtraMonthlyFee());
    }

    @Test
    void decoratorWorksOnAnyMembership() {
        Membership standardWithSpa = new SpaAccessDecorator(new StandardMembership(40.0), 10.0);
        assertEquals(MembershipType.STANDARD, standardWithSpa.getType());
        assertEquals(50.0, standardWithSpa.getMonthlyPrice());
        assertEquals(new StandardMembership(40.0).getConditions(), standardWithSpa.getConditions());
    }

    @Test
    void invalidDecoratorsAreRejected() {
        assertThrows(NullPointerException.class, () -> new SpaAccessDecorator(null, 10.0));
        assertThrows(IllegalArgumentException.class, () -> new SpaAccessDecorator(new PremiumMembership(60), -1));
    }
}
