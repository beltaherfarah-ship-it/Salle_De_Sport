package com.gym.util;

import com.gym.enums.MembershipType;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PricingConfigTest {

    @Test
    void shippedPropertiesFileMatchesDefaults() {
        assertEquals(PricingConfig.defaults(), PricingConfig.load(PricingConfig.DEFAULT_RESOURCE));
    }

    @Test
    void missingResourceFallsBackToDefaults() {
        assertEquals(PricingConfig.defaults(), PricingConfig.load("/does-not-exist.properties"));
    }

    @Test
    void propertiesAreParsed() {
        Properties p = new Properties();
        p.setProperty("membership.fee.student", "20");
        p.setProperty("membership.fee.standard", "35");
        p.setProperty("membership.fee.premium", "55");
        p.setProperty("option.fee.personalCoaching", "12");
        p.setProperty("option.fee.spaAccess", "9");
        p.setProperty("option.fee.nutritionPlan", "7");
        p.setProperty("session.basePrice", "12.5");
        p.setProperty("discount.student", "0.5");
        p.setProperty("surcharge.premium", "0.1");
        p.setProperty("discount.offPeak", "0.25");
        p.setProperty("peak.hours", "06:00-08:00, 18:00-22:00");

        PricingConfig config = PricingConfig.fromProperties(p);

        assertEquals(20.0, config.monthlyFee(MembershipType.STUDENT));
        assertEquals(12.5, config.baseSessionPrice());
        assertEquals(0.25, config.offPeakDiscountRate());
        assertEquals(2, config.peakHours().size());
        assertTrue(config.peakHours().get(1).contains(LocalTime.of(21, 59)));
    }

    @Test
    void invalidValuesAreRejected() {
        Properties p = new Properties();
        p.setProperty("membership.fee.student", "abc");
        assertThrows(IllegalArgumentException.class, () -> PricingConfig.fromProperties(p));
        assertThrows(IllegalArgumentException.class, () -> PricingConfig.fromProperties(new Properties()));
    }

    @Test
    void timeRangeIsHalfOpen() {
        TimeRange range = TimeRange.parse("17:00-21:00");
        assertTrue(range.contains(LocalTime.of(17, 0)));
        assertTrue(range.contains(LocalTime.of(20, 59)));
        assertFalse(range.contains(LocalTime.of(21, 0)));
        assertEquals("17:00-21:00", range.toString());
        assertThrows(IllegalArgumentException.class, () -> TimeRange.parse("21:00-17:00"));
        assertThrows(IllegalArgumentException.class, () -> TimeRange.parse("17:00"));
    }

    @Test
    void moneyHelpersRoundAndFormat() {
        assertEquals(5.6, Money.round(5.6000000001));
        assertEquals(0.13, Money.round(0.125));
        assertEquals("9.60 EUR", Money.format(9.6));
        assertEquals("20%", Money.percent(0.2));
    }
}
