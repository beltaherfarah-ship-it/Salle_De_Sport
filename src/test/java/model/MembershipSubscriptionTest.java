package com.gym.model;

import com.gym.TestFixtures;
import com.gym.enums.MembershipType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MembershipSubscriptionTest {

    @Test
    void subscriptionIsBuiltFromMembershipOffer() {
        MembershipSubscription s = MembershipSubscription.of(new StudentMembership(25.0), 4, TestFixtures.TODAY);
        assertEquals(4, s.getMemberId());
        assertEquals(MembershipType.STUDENT, s.getType());
        assertEquals(25.0, s.getMonthlyPrice());
        assertEquals(TestFixtures.TODAY.plusMonths(6), s.getEndDate());
        assertTrue(s.isActive());
        assertEquals(3, s.getBenefits().size());
    }

    @Test
    void validityDependsOnPeriodAndActiveFlag() {
        LocalDate start = TestFixtures.TODAY;
        MembershipSubscription active = new MembershipSubscription(1, 1, MembershipType.STANDARD, "d", 40, 12,
                List.of("b"), start, start.plusMonths(12), true);
        MembershipSubscription inactive = new MembershipSubscription(2, 1, MembershipType.STANDARD, "d", 40, 12,
                List.of("b"), start, start.plusMonths(12), false);

        assertTrue(active.isValidOn(start));
        assertTrue(active.isValidOn(start.plusMonths(12)));
        assertFalse(active.isValidOn(start.plusMonths(12).plusDays(1)));
        assertFalse(active.isValidOn(start.minusDays(1)));
        assertFalse(inactive.isValidOn(start.plusDays(1)));
    }
}
