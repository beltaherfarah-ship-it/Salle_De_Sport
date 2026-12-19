package SalleDeSport;

public class ApplicationContext {

    private final boolean sampleDataLoaded;
    private final MemberService memberService;
    private final MembershipService membershipService;
    private final CourseService courseService;
    private final ReservationService reservationService;
    private final PricingService pricingService;
    private final NotificationService notificationService;
    private final GymFacade facade;

    public ApplicationContext(Path databaseFile, Clock clock, Consumer<String> notificationOutput,
                              boolean loadSampleData) {
        // Database
        ConnectionProvider connectionProvider = new DatabaseConnection(databaseFile);
        this.sampleDataLoaded = new DatabaseInitializer(connectionProvider).initialize(loadSampleData);
        SqlExecutor sql = new SqlExecutor(connectionProvider);

        // Repositories
        MemberRepository memberRepository = new SqliteMemberRepository(sql);
        MembershipRepository membershipRepository = new SqliteMembershipRepository(sql);
        CourseRepository courseRepository = new SqliteCourseRepository(sql);
        ReservationRepository reservationRepository = new SqliteReservationRepository(sql);
        NotificationRepository notificationRepository = new SqliteNotificationRepository(sql);

        // Configuration
        PricingConfig pricingConfig = PricingConfig.load(PricingConfig.DEFAULT_RESOURCE);

        // Observer pattern: subject + observers
        NotificationCenter notificationCenter = new NotificationCenter();
        NotificationMessageFormatter formatter = new NotificationMessageFormatter();
        List<NotificationObserver> observers = List.of(
                new EmailNotificationObserver(notificationRepository, formatter, notificationOutput),
                new SmsNotificationObserver(notificationRepository, formatter, notificationOutput),
                new InternalNotificationObserver(notificationRepository, formatter, notificationOutput));
        observers.forEach(notificationCenter::subscribe);

        // Factory Method pattern
        MembershipFactoryProvider factories = new MembershipFactoryProvider(List.of(
                new StudentMembershipFactory(pricingConfig),
                new StandardMembershipFactory(pricingConfig),
                new PremiumMembershipFactory(pricingConfig)));

        // Strategy pattern
        this.pricingService = new PricingService(List.of(
                new StudentPricingStrategy(pricingConfig),
                new StandardPricingStrategy(pricingConfig),
                new PremiumPricingStrategy(pricingConfig)),
                new PeakHoursPolicy(pricingConfig), pricingConfig);

        // Services
        this.memberService = new MemberService(memberRepository, reservationRepository, new MemberValidator(),
                notificationCenter, clock);
        this.membershipService = new MembershipService(factories, membershipRepository, memberRepository,
                pricingConfig, clock);
        this.courseService = new CourseService(courseRepository, reservationRepository, memberRepository,
                new CourseValidator(), notificationCenter, clock);
        this.reservationService = new ReservationService(reservationRepository, memberRepository, courseRepository,
                membershipService, pricingService, notificationCenter, clock);
        this.notificationService = new NotificationService(notificationRepository, notificationCenter, observers);

        // Facade pattern
        this.facade = new GymFacade(memberService, membershipService, courseService, reservationService,
                pricingService);
    }

    /** Builds the console menus on top of the services. */
    public MainMenu createMainMenu(Scanner scanner, PrintStream out) {
        ConsoleIO io = new ConsoleIO(scanner, out);
        MenuRunner runner = new MenuRunner(io);
        TablePrinter printer = new TablePrinter(io);
        return new MainMenu(runner, List.of(
                new MemberMenu(io, runner, printer, facade, memberService),
                new MembershipMenu(io, runner, printer, facade, membershipService, memberService),
                new CourseMenu(io, runner, printer, courseService),
                new ReservationMenu(io, runner, printer, facade, reservationService, courseService),
                new PricingMenu(io, runner, printer, facade, pricingService),
                new NotificationMenu(io, runner, printer, notificationService),
                new DesignPatternMenu(io, runner, printer, facade, membershipService, pricingService)));
    }

    public boolean isSampleDataLoaded() {
        return sampleDataLoaded;
    }

    public MemberService getMemberService() {
        return memberService;
    }

    public MembershipService getMembershipService() {
        return membershipService;
    }

    public CourseService getCourseService() {
        return courseService;
    }

    public ReservationService getReservationService() {
        return reservationService;
    }

    public PricingService getPricingService() {
        return pricingService;
    }

    public NotificationService getNotificationService() {
        return notificationService;
    }

    public GymFacade getFacade() {
        return facade;
    }
}

