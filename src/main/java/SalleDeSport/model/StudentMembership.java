package SalleDeSport.model;

public class StudentMembership extends AbstractMembership {

    public static final int DURATION_MONTHS = 6;

    public StudentMembership(double monthlyPrice) {
        super(MembershipType.STUDENT,
                "Student Membership",
                "Affordable membership for students",
                monthlyPrice,
                DURATION_MONTHS,
                List.of("Access to the fitness area",
                        "Access to all group courses",
                        "Student discount on every course session"),
                List.of("Valid student card required",
                        "Age 26 or under",
                        "Minimum commitment of 6 months"));
    }
}

