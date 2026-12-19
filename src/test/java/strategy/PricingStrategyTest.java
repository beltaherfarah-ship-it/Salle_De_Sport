package com.gym.strategy;

import com.gym.enums.MembershipType;
import com.gym.enums.TimePeriod;
import com.gym.model.PriceQuote;
import com.gym.util.PricingConfig;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Strategy pattern tests: the six combinations membership type x time period.
 * Base price 10 EUR, student -30%, premium +20%, off-peak -20%.
 */
class PricingStrategyTest {

    private static final double DELTA = 0.001;
    private final PricingConfig config = PricingConfig.defaults();

    @Test
    void studentPeak() {
        assertEquals(7.00, new StudentPricingStrategy(config).calculate(TimePeriod.PEAK).finalPrice(), DELTA);
    }

    @Test
    void studentOffPeak() {
        assertEquals(5.60, new StudentPricingStrategy(config).calculate(TimePeriod.OFF_PEAK).finalPrice(), DELTA);
    }

    @Test
    void standardPeak() {
        assertEquals(10.00, new StandardPricingStrategy(config).calculate(TimePeriod.PEAK).finalPrice(), DELTA);
    }

    @Test
    void standardOffPeak() {
        assertEquals(8.00, new StandardPricingStrategy(config).calculate(TimePeriod.OFF_PEAK).finalPrice(), DELTA);
    }

    @Test
    void premiumPeak() {
        assertEquals(12.00, new PremiumPricingStrategy(config).calculate(TimePeriod.PEAK).finalPrice(), DELTA);
    }

    @Test
    void premiumOffPeak() {
        assertEquals(9.60, new PremiumPricingStrategy(config).calculate(TimePeriod.OFF_PEAK).finalPrice(), DELTA);
    }

    @Test
    void quoteContainsAClearExplanation() {
        PriceQuote quote = new StudentPricingStrategy(config).calculate(TimePeriod.OFF_PEAK);

        assertEquals(MembershipType.STUDENT, quote.membershipType());
        assertEquals(TimePeriod.OFF_PEAK, quote.period());
        assertEquals(10.0, quote.basePrice(), DELTA);
        assertEquals("StudentPricingStrategy", quote.strategyName());
        assertEquals(List.of(
                "Base session price: 10.00 EUR",
                "Student discount -30%: 7.00 EUR",
                "Off-peak discount -20%: 5.60 EUR",
                "Final price: 5.60 EUR"), quote.explanation());
        assertTrue(quote.summary().contains("5.60 EUR"));
    }

    @Test
    void strategiesAreInterchangeableThroughTheInterface() {
        List<PricingStrategy> strategies = List.of(new StudentPricingStrategy(config),
                new StandardPricingStrategy(config), new PremiumPricingStrategy(config));
        for (PricingStrategy strategy : strategies) {
            PriceQuote peak = strategy.calculate(TimePeriod.PEAK);
            PriceQuote offPeak = strategy.calculate(TimePeriod.OFF_PEAK);
            assertEquals(strategy.getMembershipType(), peak.membershipType());
            assertTrue(offPeak.finalPrice() < peak.finalPrice(), "Off-peak must be cheaper");
        }
    }

    @Test
    void pricesFollowTheCentralizedConfiguration() {
        PricingConfig custom = new PricingConfig(Map.of(MembershipType.STUDENT, 1.0, MembershipType.STANDARD, 1.0,
                MembershipType.PREMIUM, 1.0), 0, 0, 0, 20.0, 0.5, 0.25, 0.1, List.of());
        assertEquals(10.0, new StudentPricingStrategy(custom).calculate(TimePeriod.PEAK).finalPrice(), DELTA);
        assertEquals(22.5, new PremiumPricingStrategy(custom).calculate(TimePeriod.OFF_PEAK).finalPrice(), DELTA);
    }
}
