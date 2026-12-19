package SalleDeSport.console;


public class DesignPatternMenu implements Menu {

    private final ConsoleIO io;
    private final MenuRunner runner;
    private final TablePrinter printer;
    private final GymFacade facade;
    private final MembershipService membershipService;
    private final PricingService pricingService;

    public DesignPatternMenu(ConsoleIO io, MenuRunner runner, TablePrinter printer, GymFacade facade,
                             MembershipService membershipService, PricingService pricingService) {
        this.io = io;
        this.runner = runner;
        this.printer = printer;
        this.facade = facade;
        this.membershipService = membershipService;
        this.pricingService = pricingService;
    }

    @Override
    public String getTitle() {
        return "Demonstrate Design Patterns";
    }

    @Override
    public void open() {
        runner.run("DESIGN PATTERNS", List.of(
                new MenuOption("Factory Method (creational) - memberships", this::factoryMethod),
                new MenuOption("Strategy (behavioral) - dynamic pricing", this::strategy),
                new MenuOption("Observer (behavioral) - notifications", this::observer),
                new MenuOption("State (behavioral) - reservation lifecycle", this::state),
                new MenuOption("Decorator (structural) - premium benefits", this::decorator),
                new MenuOption("Facade (structural) - simplified workflows", this::facade),
                new MenuOption("Run all demonstrations", this::runAll)
        ), "Back to main menu");
    }

    private void runAll() {
        factoryMethod();
        strategy();
        observer();
        state();
        decorator();
        facade();
    }

    private void factoryMethod() {
        io.section("FACTORY METHOD");
        io.println("MembershipService asks MembershipFactoryProvider for a factory, then calls createMembership().");
        io.println("The service never uses 'new StudentMembership(...)': each factory decides the concrete class.");
        for (MembershipType type : MembershipType.values()) {
            Membership membership = membershipService.createMembership(type, false);
            io.printf("  %-9s -> %-26s %s/month%n", type.getLabel(), membership.getClass().getSimpleName(),
                    Money.format(membership.getMonthlyPrice()));
        }
    }

    private void strategy() {
        io.section("STRATEGY");
        io.println("PricingService selects the PricingStrategy from the membership type at runtime.");
        for (PriceQuote quote : pricingService.priceTable()) {
            io.printf("  %-26s %-16s -> %s%n", quote.strategyName(), quote.period().getLabel(),
                    Money.format(quote.finalPrice()));
        }
    }

    private void observer() {
        io.section("OBSERVER");
        io.println("A temporary NotificationCenter (subject) with 3 observers. History is kept in memory only.");
        List<Notification> recorded = new ArrayList<>();
        NotificationMessageFormatter formatter = new NotificationMessageFormatter();
        NotificationCenter subject = new NotificationCenter(io::println);
        subject.subscribe(new EmailNotificationObserver(n -> add(recorded, n), formatter, io::println));
        subject.subscribe(new SmsNotificationObserver(n -> add(recorded, n), formatter, io::println));
        subject.subscribe(new InternalNotificationObserver(n -> add(recorded, n), formatter, io::println));

        io.println("publish(MEMBER_REGISTERED) ->");
        subject.publish(new GymEvent(NotificationEvent.MEMBER_REGISTERED, null, "Demo Member",
                "demo.member@email.com", "+33600000000", "Membership type: Standard.", LocalDateTime.now().withNano(0)));
        io.println(recorded.size() + " observers were notified with a single publish() call.");
    }

    private static Notification add(List<Notification> list, Notification notification) {
        list.add(notification);
        return notification;
    }

    private void state() {
        io.section("STATE");
        Reservation reservation = new Reservation(1, 1, 10.0, TimePeriod.PEAK, LocalDateTime.now());
        io.println("New reservation                 -> " + stateOf(reservation));
        reservation.confirm(LocalDateTime.now());
        io.println("confirm()                       -> " + stateOf(reservation));
        tryTransition("confirm() again", () -> reservation.confirm(LocalDateTime.now()), reservation);
        reservation.cancel(LocalDateTime.now());
        io.println("cancel()                        -> " + stateOf(reservation));
        tryTransition("confirm() after cancellation", () -> reservation.confirm(LocalDateTime.now()), reservation);
        tryTransition("cancel() again", () -> reservation.cancel(LocalDateTime.now()), reservation);
    }

    private void tryTransition(String label, Runnable transition, Reservation reservation) {
        try {
            transition.run();
            io.println(String.format("%-31s -> %s", label, stateOf(reservation)));
        } catch (RuntimeException e) {
            io.println(String.format("%-31s -> REJECTED: %s", label, e.getMessage()));
        }
    }

    private static String stateOf(Reservation reservation) {
        return reservation.getStatus() + " (" + reservation.getState().getClass().getSimpleName() + ")";
    }

    private void decorator() {
        io.section("DECORATOR");
        Membership basic = membershipService.createBasicPremiumMembership();
        Membership decorated = membershipService.createMembership(MembershipType.PREMIUM, true);
        io.println("Basic object     : " + basic.getClass().getSimpleName() + " - "
                + Money.format(basic.getMonthlyPrice()) + "/month, " + basic.getBenefits().size() + " benefits");
        io.println("Decorated object : " + decorated.getClass().getSimpleName()
                + " wrapping SpaAccessDecorator wrapping PersonalCoachingDecorator wrapping PremiumMembership");
        io.println("                   " + Money.format(decorated.getMonthlyPrice()) + "/month, "
                + decorated.getBenefits().size() + " benefits");
        io.println("Added benefits   :");
        decorated.getBenefits().stream()
                .filter(b -> !basic.getBenefits().contains(b))
                .forEach(b -> io.println("   + " + b));
    }

    private void facade() {
        io.section("FACADE");
        io.println("The console calls one GymFacade method instead of coordinating 5 services:");
        io.println("  registerMember()  -> MembershipService + MemberService + notifications");
        io.println("  bookCourse()      -> MemberService + CourseService + PricingService + ReservationService");
        io.println("  cancelReservation(), changeMembership(), calculatePrice(), calculatePriceForMember()");
        io.println("Example: facade.calculatePrice(PREMIUM, OFF_PEAK)");
        printer.quote(facade.calculatePrice(MembershipType.PREMIUM, TimePeriod.OFF_PEAK));
    }
}

