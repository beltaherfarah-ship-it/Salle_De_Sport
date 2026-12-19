package SalleDeSport.console;

public class MembershipMenu implements Menu {

    private final ConsoleIO io;
    private final MenuRunner runner;
    private final TablePrinter printer;
    private final GymFacade facade;
    private final MembershipService membershipService;
    private final MemberService memberService;

    public MembershipMenu(ConsoleIO io, MenuRunner runner, TablePrinter printer, GymFacade facade,
                          MembershipService membershipService, MemberService memberService) {
        this.io = io;
        this.runner = runner;
        this.printer = printer;
        this.facade = facade;
        this.membershipService = membershipService;
        this.memberService = memberService;
    }

    @Override
    public String getTitle() {
        return "Membership Management";
    }

    @Override
    public void open() {
        runner.run("MEMBERSHIP MANAGEMENT", List.of(
                new MenuOption("Display membership offers", this::displayOffers),
                new MenuOption("Compare basic and decorated Premium membership", this::compareBasicAndDecorated),
                new MenuOption("Display the membership of a member", this::displayMemberMembership),
                new MenuOption("Change / renew the membership of a member", this::changeMembership)
        ), "Back to main menu");
    }

    private void displayOffers() {
        io.section("Membership offers (created by the factories)");
        for (Membership membership : membershipService.getCatalog()) {
            io.println();
            printer.membership(membership);
        }
    }

    private void compareBasicAndDecorated() {
        Membership basic = membershipService.createBasicPremiumMembership();
        Membership decorated = membershipService.createMembership(MembershipType.PREMIUM, false);
        Membership withNutrition = membershipService.createMembership(MembershipType.PREMIUM, true);

        io.section("1) Basic Premium membership (no decorator)");
        printer.membership(basic);
        io.section("2) Premium membership sold to members (coaching + spa decorators)");
        printer.membership(decorated);
        io.section("3) Premium + optional nutrition plan (one more decorator)");
        printer.membership(withNutrition);
        io.println();
        io.info("Monthly price: " + Money.format(basic.getMonthlyPrice()) + " -> "
                + Money.format(decorated.getMonthlyPrice()) + " -> " + Money.format(withNutrition.getMonthlyPrice())
                + ". The PremiumMembership class itself was never modified.");
    }

    private void displayMemberMembership() {
        Member member = memberService.findById(io.readInt("Member ID:"));
        io.section("Memberships of " + member.getFullName());
        List<MembershipSubscription> history = membershipService.getHistory(member.getId());
        if (history.isEmpty()) {
            io.info("This member has no membership.");
        }
        history.forEach(printer::subscription);
        try {
            membershipService.checkCanBook(member);
            io.success("This member can book courses.");
        } catch (RuntimeException e) {
            io.info("This member cannot book: " + e.getMessage());
        }
    }

    private void changeMembership() {
        Member member = memberService.findById(io.readInt("Member ID:"));
        io.println("Current type: " + member.getMembershipType().getLabel());
        io.println("New membership type:");
        MembershipType type = io.readChoice("Choose a membership:", MembershipType.values(), MembershipType::getLabel);
        boolean nutritionPlan = type == MembershipType.PREMIUM
                && io.confirm("Add the optional nutrition plan?");
        if (io.confirm("Replace the current membership of " + member.getFullName() + "?")) {
            MembershipSubscription subscription = facade.changeMembership(member.getId(), type, nutritionPlan);
            io.success("New membership saved:");
            printer.subscription(subscription);
        } else {
            io.info("Operation cancelled.");
        }
    }
}
