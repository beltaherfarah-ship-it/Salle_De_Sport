package SalleDeSport.console;


public class ReservationMenu implements Menu {

    private final ConsoleIO io;
    private final MenuRunner runner;
    private final TablePrinter printer;
    private final GymFacade facade;
    private final ReservationService reservationService;
    private final CourseService courseService;

    public ReservationMenu(ConsoleIO io, MenuRunner runner, TablePrinter printer, GymFacade facade,
                           ReservationService reservationService, CourseService courseService) {
        this.io = io;
        this.runner = runner;
        this.printer = printer;
        this.facade = facade;
        this.reservationService = reservationService;
        this.courseService = courseService;
    }

    @Override
    public String getTitle() {
        return "Reservation Management";
    }

    @Override
    public void open() {
        runner.run("RESERVATION MANAGEMENT", List.of(
                new MenuOption("Book a course (create + confirm)", this::bookCourse),
                new MenuOption("Create a pending reservation", this::createPending),
                new MenuOption("Confirm a reservation", this::confirm),
                new MenuOption("Cancel a reservation", this::cancel),
                new MenuOption("Display active reservations", this::displayActive),
                new MenuOption("Display all reservations", this::displayAll),
                new MenuOption("Display reservation history of a member", this::displayHistory),
                new MenuOption("Check course availability", this::checkAvailability)
        ), "Back to main menu");
    }

    private void bookCourse() {
        io.section("Upcoming courses with available places");
        printer.courses(courseService.findAvailable());
        int memberId = io.readInt("Member ID:");
        int courseId = io.readInt("Course ID:");
        BookingResult result = facade.bookCourse(memberId, courseId);
        io.success("Reservation #" + result.reservation().getId() + " CONFIRMED for '" + result.course().getName()
                + "'. Places left: " + result.course().getAvailablePlaces() + ".");
        printer.quote(result.quote());
    }

    private void createPending() {
        io.section("Upcoming courses with available places");
        printer.courses(courseService.findAvailable());
        int memberId = io.readInt("Member ID:");
        int courseId = io.readInt("Course ID:");
        Reservation reservation = reservationService.create(memberId, courseId);
        io.success("Reservation #" + reservation.getId() + " created with status " + reservation.getStatus()
                + " (price " + Money.format(reservation.getPrice()) + ", " + reservation.getTimePeriod() + ").");
        io.info("A pending reservation does not take a place until it is confirmed.");
    }

    private void confirm() {
        int id = io.readInt("Reservation ID to confirm:");
        Reservation reservation = reservationService.confirm(id);
        io.success("Reservation #" + id + " is now " + reservation.getStatus() + ".");
    }

    private void cancel() {
        int id = io.readInt("Reservation ID to cancel:");
        Reservation reservation = reservationService.findById(id);
        if (!io.confirm("Cancel reservation #" + id + " (status " + reservation.getStatus() + ")?")) {
            io.info("Operation cancelled.");
            return;
        }
        facade.cancelReservation(id);
        io.success("Reservation #" + id + " cancelled.");
    }

    private void displayActive() {
        io.section("Active reservations (PENDING and CONFIRMED)");
        printer.reservations(reservationService.findActive());
    }

    private void displayAll() {
        io.section("All reservations");
        printer.reservations(reservationService.findAll());
    }

    private void displayHistory() {
        int memberId = io.readInt("Member ID:");
        io.section("Reservation history of member #" + memberId);
        printer.reservations(reservationService.getHistory(memberId));
    }

    private void checkAvailability() {
        Course course = reservationService.checkAvailability(io.readInt("Course ID:"));
        printer.courses(List.of(course));
        if (course.hasAvailablePlaces()) {
            io.success(course.getAvailablePlaces() + " place(s) available out of " + course.getMaxCapacity() + ".");
        } else {
            io.info("This course is FULL.");
        }
    }
}
