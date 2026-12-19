package SalleDeSport.strategy;


public interface PricingStrategy {

    /** Membership type handled by this strategy (used to select it dynamically). */
    MembershipType getMembershipType();

    PriceQuote calculate(TimePeriod period);
}
