package SalleDeSport.strategy;

public class StudentPricingStrategy implements PricingStrategy {

    private final PricingConfig config;

    public StudentPricingStrategy(PricingConfig config) {
        this.config = config;
    }

    @Override
    public MembershipType getMembershipType() {
        return MembershipType.STUDENT;
    }

    @Override
    public PriceQuote calculate(TimePeriod period) {
        List<String> explanation = new ArrayList<>();
        double base = config.baseSessionPrice();
        explanation.add("Base session price: " + Money.format(base));

        double afterStudentDiscount = Money.round(base * (1 - config.studentDiscountRate()));
        explanation.add("Student discount -" + Money.percent(config.studentDiscountRate())
                + ": " + Money.format(afterStudentDiscount));

        double finalPrice = OffPeakAdjustment.apply(afterStudentDiscount, period, config, explanation);
        explanation.add("Final price: " + Money.format(finalPrice));
        return new PriceQuote(getMembershipType(), period, base, finalPrice, explanation, getClass().getSimpleName());
    }
}

