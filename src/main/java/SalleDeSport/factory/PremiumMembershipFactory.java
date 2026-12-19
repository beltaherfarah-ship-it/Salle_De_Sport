package SalleDeSport.factory;


public class PremiumMembershipFactory extends MembershipFactory {

    public PremiumMembershipFactory(PricingConfig pricingConfig) {
        super(pricingConfig);
    }

    @Override
    public Membership createMembership() {
        Membership basic = createBasicMembership();
        Membership withCoaching = new PersonalCoachingDecorator(basic, pricingConfig.personalCoachingFee());
        return new SpaAccessDecorator(withCoaching, pricingConfig.spaAccessFee());
    }

    /** Undecorated premium membership, used to show the effect of the decorators. */
    public Membership createBasicMembership() {
        return new PremiumMembership(pricingConfig.monthlyFee(MembershipType.PREMIUM));
    }

    @Override
    public MembershipType getType() {
        return MembershipType.PREMIUM;
    }
}

