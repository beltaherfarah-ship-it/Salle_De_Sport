package SalleDeSport.decorator;

public class NutritionPlanDecorator extends MembershipDecorator {

    public NutritionPlanDecorator(Membership wrapped, double extraMonthlyFee) {
        super(wrapped, extraMonthlyFee);
    }

    @Override
    protected String addedBenefit() {
        return "Personalised nutrition plan";
    }

    @Override
    public List<String> getConditions() {
        List<String> conditions = new ArrayList<>(super.getConditions());
        conditions.add("Initial health questionnaire required for the nutrition plan");
        return List.copyOf(conditions);
    }
}
