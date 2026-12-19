package SalleDeSport.factory;

public class StudentMembershipFactory extends MembershipFactory {

    public StudentMembershipFactory(PricingConfig pricingConfig) {
        super(pricingConfig);
    }

    @Override
    public Membership createMembership() {
        return new StudentMembership(pricingConfig.monthlyFee(MembershipType.STUDENT));
    }

    @Override
    public MembershipType getType() {
        return MembershipType.STUDENT;
    }
}

