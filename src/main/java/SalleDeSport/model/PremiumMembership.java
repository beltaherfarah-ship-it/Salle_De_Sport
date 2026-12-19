package SalleDeSport.model;


public class PremiumMembership extends AbstractMembership {

    public static final int DURATION_MONTHS = 12;

    public PremiumMembership(double monthlyPrice) {
        super(MembershipType.PREMIUM,
                "Premium Membership",
                "All-inclusive membership with 24/7 access",
                monthlyPrice,
                DURATION_MONTHS,
                List.of("Unlimited 24/7 access",
                        "Access to all group courses",
                        "Priority booking",
                        "One free guest pass per month"),
                List.of("Valid identity document required",
                        "Minimum commitment of 12 months"));
    }
}

