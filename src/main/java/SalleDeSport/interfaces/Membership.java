package SalleDeSport.interfaces;


public interface Membership {

    MembershipType getType();

    String getName();

    String getDescription();

    /** Monthly price in EUR. */
    double getMonthlyPrice();

    /** Minimum commitment in months. */
    int getDurationMonths();

    List<String> getBenefits();

    List<String> getConditions();

    /** Total price for the whole commitment period. */
    default double getTotalPrice() {
        return Money.round(getMonthlyPrice() * getDurationMonths());
    }
}

