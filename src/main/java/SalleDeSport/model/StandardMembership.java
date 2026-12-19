package SalleDeSport.model;


public class StandardMembership extends AbstractMembership {

    public static final int DURATION_MONTHS = 12;

    public StandardMembership(double monthlyPrice) {
        super(MembershipType.STANDARD,
                "Standard Membership",
                "Regular membership with full access during opening hours",
                monthlyPrice,
                DURATION_MONTHS,
                List.of("Unlimited access to the fitness area",
                        "Access to all group courses",
                        "Locker room access"),
                List.of("Valid identity document required",
                        "Minimum commitment of 12 months"));
    }
}
