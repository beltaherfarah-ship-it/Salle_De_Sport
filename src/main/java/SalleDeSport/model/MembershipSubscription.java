package SalleDeSport.model;

public class MembershipSubscription {

    private int id;
    private final int memberId;
    private final MembershipType type;
    private final String description;
    private final double monthlyPrice;
    private final int durationMonths;
    private final List<String> benefits;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final boolean active;

    public MembershipSubscription(int id, int memberId, MembershipType type, String description,
                                  double monthlyPrice, int durationMonths, List<String> benefits,
                                  LocalDate startDate, LocalDate endDate, boolean active) {
        this.id = id;
        this.memberId = memberId;
        this.type = type;
        this.description = description;
        this.monthlyPrice = monthlyPrice;
        this.durationMonths = durationMonths;
        this.benefits = List.copyOf(benefits);
        this.startDate = startDate;
        this.endDate = endDate;
        this.active = active;
    }

    /** Builds an active subscription from a membership offer (basic or decorated). */
    public static MembershipSubscription of(Membership membership, int memberId, LocalDate startDate) {
        return new MembershipSubscription(0, memberId, membership.getType(), membership.getDescription(),
                membership.getMonthlyPrice(), membership.getDurationMonths(), membership.getBenefits(),
                startDate, startDate.plusMonths(membership.getDurationMonths()), true);
    }

    /** A subscription is valid when it is active and the date is inside its period. */
    public boolean isValidOn(LocalDate date) {
        return active && !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMemberId() {
        return memberId;
    }

    public MembershipType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public double getMonthlyPrice() {
        return monthlyPrice;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public List<String> getBenefits() {
        return benefits;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public String toString() {
        return "MembershipSubscription{id=" + id + ", member=" + memberId + ", type=" + type
                + ", " + startDate + " -> " + endDate + ", active=" + active + "}";
    }
}
