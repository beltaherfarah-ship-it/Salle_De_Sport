package SalleDeSport.model;

public abstract class AbstractMembership implements Membership {

    private final MembershipType type;
    private final String name;
    private final String description;
    private final double monthlyPrice;
    private final int durationMonths;
    private final List<String> benefits;
    private final List<String> conditions;

    protected AbstractMembership(MembershipType type, String name, String description, double monthlyPrice,
                                 int durationMonths, List<String> benefits, List<String> conditions) {
        this.type = Objects.requireNonNull(type);
        this.name = Objects.requireNonNull(name);
        this.description = Objects.requireNonNull(description);
        if (monthlyPrice < 0 || durationMonths <= 0) {
            throw new IllegalArgumentException("Invalid price or duration for " + name);
        }
        this.monthlyPrice = monthlyPrice;
        this.durationMonths = durationMonths;
        this.benefits = List.copyOf(benefits);
        this.conditions = List.copyOf(conditions);
    }

    @Override
    public MembershipType getType() {
        return type;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public double getMonthlyPrice() {
        return monthlyPrice;
    }

    @Override
    public int getDurationMonths() {
        return durationMonths;
    }

    @Override
    public List<String> getBenefits() {
        return benefits;
    }

    @Override
    public List<String> getConditions() {
        return conditions;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" + name + ", " + monthlyPrice + " EUR/month}";
    }
}
