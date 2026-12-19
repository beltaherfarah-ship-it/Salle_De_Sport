package SalleDeSport.console;


public class PricingMenu implements Menu {

    private final ConsoleIO io;
    private final MenuRunner runner;
    private final TablePrinter printer;
    private final GymFacade facade;
    private final PricingService pricingService;

    public PricingMenu(ConsoleIO io, MenuRunner runner, TablePrinter printer, GymFacade facade,
                       PricingService pricingService) {
        this.io = io;
        this.runner = runner;
        this.printer = printer;
        this.facade = facade;
        this.pricingService = pricingService;
    }

    @Override
    public String getTitle() {
        return "Pricing Management";
    }

    @Override
    public void open() {
        runner.run("PRICING MANAGEMENT", List.of(
                new MenuOption("Display the pricing configuration", this::displayConfiguration),
                new MenuOption("Display the price table (6 combinations)", this::displayTable),
                new MenuOption("Calculate a price (membership + period)", this::calculate),
                new MenuOption("Calculate the price of a course for a member", this::calculateForMember)
        ), "Back to main menu");
    }

    private void displayConfiguration() {
        PricingConfig c = pricingService.getConfig();
        io.section("Pricing configuration (src/main/resources/pricing.properties)");
        for (MembershipType type : MembershipType.values()) {
            io.println("  Monthly fee " + type.getLabel() + ": " + Money.format(c.monthlyFee(type)));
        }
        io.println("  Option personal coaching : +" + Money.format(c.personalCoachingFee()) + "/month");
        io.println("  Option spa access        : +" + Money.format(c.spaAccessFee()) + "/month");
        io.println("  Option nutrition plan    : +" + Money.format(c.nutritionPlanFee()) + "/month");
        io.println("  Base session price       : " + Money.format(c.baseSessionPrice()));
        io.println("  Student discount         : -" + Money.percent(c.studentDiscountRate()));
        io.println("  Premium surcharge        : +" + Money.percent(c.premiumSurchargeRate()));
        io.println("  Off-peak discount        : -" + Money.percent(c.offPeakDiscountRate()));
        io.println("  Peak hours               : " + c.peakHours().stream().map(Object::toString)
                .collect(Collectors.joining(", ")));
    }

    private void displayTable() {
        io.section("Price of one course session");
        io.printf("%-10s %-16s %-12s %-26s%n", "Membership", "Period", "Price", "Strategy");
        for (PriceQuote q : pricingService.priceTable()) {
            io.printf("%-10s %-16s %-12s %-26s%n", q.membershipType().getLabel(), q.period().getLabel(),
                    Money.format(q.finalPrice()), q.strategyName());
        }
    }

    private void calculate() {
        io.println("Membership type:");
        MembershipType type = io.readChoice("Choose a membership:", MembershipType.values(), MembershipType::getLabel);
        io.println("Time period:");
        TimePeriod period = io.readChoice("Choose a period:", TimePeriod.values(), TimePeriod::getLabel);
        io.section("Price calculation");
        printer.quote(facade.calculatePrice(type, period));
    }

    private void calculateForMember() {
        int memberId = io.readInt("Member ID:");
        int courseId = io.readInt("Course ID:");
        io.section("Price calculation");
        printer.quote(facade.calculatePriceForMember(memberId, courseId));
    }
}
