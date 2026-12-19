package SalleDeSport.decorator;

public abstract class MembershipDecorator implements Membership {

    private final Membership wrapped;
    private final double extraMonthlyFee;

    protected MembershipDecorator(Membership wrapped, double extraMonthlyFee) {
        this.wrapped = Objects.requireNonNull(wrapped, "wrapped membership");
        if (extraMonthlyFee < 0) {
            throw new IllegalArgumentException("Extra fee must be >= 0");
        }
        this.extraMonthlyFee = extraMonthlyFee;
    }

    /** Name of the benefit added by this decorator. */
    protected abstract String addedBenefit();

    @Override
    public MembershipType getType() {
        return wrapped.getType();
    }

    @Override
    public String getName() {
        return wrapped.getName();
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + " + addedBenefit();
    }

    @Override
    public double getMonthlyPrice() {
        return Money.round(wrapped.getMonthlyPrice() + extraMonthlyFee);
    }

    @Override
    public int getDurationMonths() {
        return wrapped.getDurationMonths();
    }

    @Override
    public List<String> getBenefits() {
        List<String> benefits = new ArrayList<>(wrapped.getBenefits());
        benefits.add(addedBenefit() + " (+" + Money.format(extraMonthlyFee) + "/month)");
        return List.copyOf(benefits);
    }

    @Override
    public List<String> getConditions() {
        return wrapped.getConditions();
    }

    public Membership getWrapped() {
        return wrapped;
    }

    public double getExtraMonthlyFee() {
        return extraMonthlyFee;
    }
}
