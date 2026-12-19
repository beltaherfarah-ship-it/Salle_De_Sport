package SalleDeSport.strategy;

final class OffPeakAdjustment {

    private OffPeakAdjustment() {
    }

    /**
     * Applies the off-peak discount when needed and appends the explanation line.
     *
     * @return the adjusted amount, rounded to cents
     */
    static double apply(double amount, TimePeriod period, PricingConfig config, List<String> explanation) {
        if (period == TimePeriod.OFF_PEAK) {
            double discounted = Money.round(amount * (1 - config.offPeakDiscountRate()));
            explanation.add("Off-peak discount -" + Money.percent(config.offPeakDiscountRate())
                    + ": " + Money.format(discounted));
            return discounted;
        }
        explanation.add("Peak hours: no off-peak discount");
        return Money.round(amount);
    }
}
