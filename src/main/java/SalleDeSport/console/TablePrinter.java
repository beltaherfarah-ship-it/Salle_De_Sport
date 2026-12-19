package SalleDeSport.console;

<<<<<<< HEAD

=======
>>>>>>> test
public class TablePrinter {

    private final ConsoleIO io;

    public TablePrinter(ConsoleIO io) {
        this.io = io;
    }

    public void members(List<Member> members) {
        if (members.isEmpty()) {
            io.info("No member found.");
            return;
        }
        io.printf("%-4s %-24s %-30s %-14s %-9s %-10s %-10s%n",
                "ID", "Name", "Email", "Phone", "Type", "Registered", "Status");
        for (Member m : members) {
            io.printf("%-4d %-24s %-30s %-14s %-9s %-10s %-10s%n", m.getId(), cut(m.getFullName(), 24),
                    cut(m.getEmail(), 30), m.getPhone(), m.getMembershipType().getLabel(),
                    DateTimeUtils.format(m.getRegistrationDate()), m.getStatus());
        }
        io.println(members.size() + " member(s).");
    }

    public void courses(List<Course> courses) {
        if (courses.isEmpty()) {
            io.info("No course found.");
            return;
        }
        io.printf("%-4s %-16s %-16s %-10s %-11s %-8s %-30s%n",
                "ID", "Name", "Coach", "Date", "Time", "Places", "Description");
        for (Course c : courses) {
            io.printf("%-4d %-16s %-16s %-10s %-11s %-8s %-30s%n", c.getId(), cut(c.getName(), 16),
                    cut(c.getCoach(), 16), DateTimeUtils.format(c.getDate()),
                    DateTimeUtils.format(c.getStartTime()) + "-" + DateTimeUtils.format(c.getEndTime()),
                    c.getAvailablePlaces() + "/" + c.getMaxCapacity(), cut(c.getDescription(), 30));
        }
        io.println(courses.size() + " course(s).");
    }

    public void reservations(List<ReservationDetails> reservations) {
        if (reservations.isEmpty()) {
            io.info("No reservation found.");
            return;
        }
        io.printf("%-4s %-20s %-16s %-10s %-6s %-10s %-9s %-11s%n",
                "ID", "Member", "Course", "Date", "Time", "Status", "Price", "Period");
        for (ReservationDetails r : reservations) {
            io.printf("%-4d %-20s %-16s %-10s %-6s %-10s %-9s %-11s%n", r.reservationId(),
                    cut(r.memberName(), 20), cut(r.courseName(), 16), DateTimeUtils.format(r.courseDate()),
                    DateTimeUtils.format(r.startTime()), r.status(), Money.format(r.price()), r.period());
        }
        io.println(reservations.size() + " reservation(s).");
    }

    public void notifications(List<Notification> notifications) {
        if (notifications.isEmpty()) {
            io.info("No notification in the history.");
            return;
        }
        for (Notification n : notifications) {
            io.printf("#%-4d %s  %-8s %-24s to %s%n", n.id(), DateTimeUtils.format(n.createdAt()), n.channel(),
                    n.event(), n.recipient());
            io.println("       " + n.message());
        }
        io.println(notifications.size() + " notification(s).");
    }

    public void membership(Membership membership) {
        io.println(membership.getName() + "  [" + membership.getClass().getSimpleName() + "]");
        io.println("  Description : " + membership.getDescription());
        io.println("  Price       : " + Money.format(membership.getMonthlyPrice()) + " / month");
        io.println("  Duration    : " + membership.getDurationMonths() + " months (total "
                + Money.format(membership.getTotalPrice()) + ")");
        io.println("  Benefits    :");
        membership.getBenefits().forEach(b -> io.println("     - " + b));
        io.println("  Conditions  :");
        membership.getConditions().forEach(c -> io.println("     - " + c));
    }

    public void subscription(MembershipSubscription s) {
        io.println("  #" + s.getId() + " " + s.getType().getLabel() + " - " + Money.format(s.getMonthlyPrice())
                + "/month - from " + s.getStartDate() + " to " + s.getEndDate()
                + (s.isActive() ? " (ACTIVE)" : " (inactive)"));
        io.println("     " + s.getDescription());
        s.getBenefits().forEach(b -> io.println("     - " + b));
    }

    public void quote(PriceQuote quote) {
        io.println("Strategy used: " + quote.strategyName());
        io.println(quote.membershipType().getLabel() + " membership - " + quote.period().getLabel());
        quote.explanation().forEach(line -> io.println("  - " + line));
    }

    private static String cut(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max - 1) + ".";
    }
}
<<<<<<< HEAD
=======

>>>>>>> test
