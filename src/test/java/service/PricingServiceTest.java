package com.gym.service;

import com.gym.TestFixtures;
import com.gym.enums.MembershipType;
import com.gym.enums.TimePeriod;
import com.gym.model.PriceQuote;
import com.gym.strategy.PremiumPricingStrategy;
import com.gym.strategy.StandardPricingStrategy;
import com.gym.strategy.StudentPricingStrategy;
import com.gym.util.PricingConfig;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Strategy pattern context: dynamic selection of the strategy and of the time period.
 */
class PricingServiceTest {

    private final PricingConfig config = PricingConfig.defaults();
    private final PricingService service = new PricingService(List.of(new StudentPricingStrategy(config),
            new StandardPricingStrategy(config), new PremiumPricingStrategy(config)),
            new PeakHoursPolicy(config), config);

    @Test
    void strategyIsSelectedFromMembershipType() {
        assertInstanceOf(StudentPricingStrategy.class, service.strategyFor(MembershipType.STUDENT));
        assertInstanceOf(StandardPricingStrategy.class, service.strategyFor(MembershipType.STANDARD));
        assertInstanceOf(PremiumPricingStrategy.class, service.strategyFor(MembershipType.PREMIUM));
        assertSame(config, service.getConfig());
    }

    @Test
    void periodIsComputedFromStartTime() {
        assertEquals(TimePeriod.OFF_PEAK, service.periodOf(LocalTime.of(6, 59)));
        assertEquals(TimePeriod.PEAK, service.periodOf(LocalTime.of(7, 0)));
        assertEquals(TimePeriod.PEAK, service.periodOf(LocalTime.of(8, 59)));
        assertEquals(TimePeriod.OFF_PEAK, service.periodOf(LocalTime.of(9, 0)));
        assertEquals(TimePeriod.OFF_PEAK, service.periodOf(LocalTime.of(16, 59)));
        assertEquals(TimePeriod.PEAK, service.periodOf(LocalTime.of(17, 0)));
        assertEquals(TimePeriod.OFF_PEAK, service.periodOf(LocalTime.of(21, 0)));
    }

    @Test
    void courseQuoteCombinesMemberTypeAndCourseTime() {
        PriceQuote quote = service.quoteForCourse(MembershipType.PREMIUM,
                TestFixtures.course(1, LocalTime.of(12, 30), 10, 10));
        assertEquals(TimePeriod.OFF_PEAK, quote.period());
        assertEquals(9.6, quote.finalPrice(), 0.001);
    }

    @Test
    void priceTableContainsTheSixCombinations() {
        List<PriceQuote> table = service.priceTable();
        assertEquals(6, table.size());
        assertEquals(List.of(7.0, 5.6, 10.0, 8.0, 12.0, 9.6),
                table.stream().map(PriceQuote::finalPrice).toList());
    }

    @Test
    void everyMembershipTypeNeedsAStrategy() {
        assertThrows(IllegalArgumentException.class, () -> new PricingService(
                List.of(new StudentPricingStrategy(config)), new PeakHoursPolicy(config), config));
    }
}
