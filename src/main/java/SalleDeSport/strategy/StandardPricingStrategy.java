package SalleDeSport.strategy;


public class StandardPricingStrategy implements PricingStrategy {

    private final PricingConfig config;

    public StandardPricingStrategy(PricingConfig config) {
        this.config = config;
    }

    @Override
    public MembershipType getMembershipType() {
        return MembershipType.STANDARD;
    }

    @Override
    public PriceQuote calculate(TimePeriod period) {
        List<String> explanation = new ArrayList<>();
        double base = config.baseSessionPrice();
        explanation.add("Base session price: " + Money.format(base));
        explanation.add("Standard membership: regular price, no adjustment");

        double finalPrice = OffPeakAdjustment.apply(base, period, config, explanation);
        explanation.add("Final price: " + Money.format(finalPrice));
        return new PriceQuote(getMembershipType(), period, base, finalPrice, explanation, getClass().getSimpleName());
    }
}

