package SalleDeSport.decorator;


import SalleDeSport.interfaces.Membership;


public class PersonalCoachingDecorator extends MembershipDecorator {

    public PersonalCoachingDecorator(Membership wrapped, double extraMonthlyFee) {
        super(wrapped, extraMonthlyFee);
    }

    @Override
    protected String addedBenefit() {
        return "Personal coaching (2 sessions per month)";
    }
}
