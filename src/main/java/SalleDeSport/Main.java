package SalleDeSport;


public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        PrintStream out = System.out;
        Path databaseFile = Path.of(System.getProperty("gym.db", "gym.db"));

        ApplicationContext context = new ApplicationContext(databaseFile, Clock.systemDefaultZone(), out::println, true);
        out.println("SQLite database: " + databaseFile.toAbsolutePath()
                + (context.isSampleDataLoaded() ? " (created with sample data)" : ""));

        try (Scanner scanner = new Scanner(System.in)) {
            context.createMainMenu(scanner, out).open();
        } catch (InputClosedException e) {
            out.println();
            out.println("Input closed.");
        }
        out.println("Goodbye! Thank you for using the Gym Management System.");
    }
}
