package SalleDeSport.strategy;

public class PremiumPricingStrategy implements PricingStrategy {

    private final PricingConfig config;

    public PremiumPricingStrategy(PricingConfig config) {
        this.config = config;
    }

    @Override
    public MembershipType getMembershipType() {
        return MembershipType.PREMIUM;
    }

    @Override
    public PriceQuote calculate(TimePeriod period) {
        List<String> explanation = new ArrayList<>();
        double base = config.baseSessionPrice();
        explanation.add("Base session price: " + Money.format(base));

        double withSurcharge = Money.round(base * (1 + config.premiumSurchargeRate()));
        explanation.add("Premium surcharge +" + Money.percent(config.premiumSurchargeRate())
                + ": " + Money.format(withSurcharge));

        double finalPrice = OffPeakAdjustment.apply(withSurcharge, period, config, explanation);
        explanation.add("Final price: " + Money.format(finalPrice));
        return new PriceQuote(getMembershipType(), period, base, finalPrice, explanation, getClass().getSimpleName());
    }
}

