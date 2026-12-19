package SalleDeSport.factory;

public abstract class MembershipFactory {

    protected final PricingConfig pricingConfig;

    protected MembershipFactory(PricingConfig pricingConfig) {
        this.pricingConfig = Objects.requireNonNull(pricingConfig);
    }

    /** The factory method. */
    public abstract Membership createMembership();

    /** Membership type produced by this factory. */
    public abstract MembershipType getType();
}
