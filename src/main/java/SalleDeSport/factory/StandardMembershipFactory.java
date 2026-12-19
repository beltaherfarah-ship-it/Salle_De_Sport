package SalleDeSport.factory;


public class StandardMembershipFactory extends MembershipFactory {

    public StandardMembershipFactory(PricingConfig pricingConfig) {
        super(pricingConfig);
    }

    @Override
    public Membership createMembership() {
        return new StandardMembership(pricingConfig.monthlyFee(MembershipType.STANDARD));
    }

    @Override
    public MembershipType getType() {
        return MembershipType.STANDARD;
    }
}
