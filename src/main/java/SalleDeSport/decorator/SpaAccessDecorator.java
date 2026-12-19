package SalleDeSport.decorator;

import SalleDeSport.interfaces.Membership;


public class SpaAccessDecorator extends MembershipDecorator {

    public SpaAccessDecorator(Membership wrapped, double extraMonthlyFee) {
        super(wrapped, extraMonthlyFee);
    }

    @Override
    protected String addedBenefit() {
        return "Unlimited spa and sauna access";
    }
}
