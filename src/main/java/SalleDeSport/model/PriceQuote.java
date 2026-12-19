package SalleDeSport.model;

public record PriceQuote(MembershipType membershipType, TimePeriod period, double basePrice,
                         double finalPrice, List<String> explanation, String strategyName) {

    public PriceQuote {
        explanation = List.copyOf(explanation);
    }

    public String summary() {
        return membershipType.getLabel() + " / " + period.getLabel() + " = " + Money.format(finalPrice);
    }
}
