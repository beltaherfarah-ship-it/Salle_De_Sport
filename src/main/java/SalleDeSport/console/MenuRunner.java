package SalleDeSport.console;

public class MenuRunner {

    private final ConsoleIO io;

    public MenuRunner(ConsoleIO io) {
        this.io = io;
    }

    public void run(String title, List<MenuOption> options, String exitLabel) {
        while (true) {
            io.header(title);
            for (int i = 0; i < options.size(); i++) {
                io.println((i + 1) + ". " + options.get(i).label());
            }
            io.println("0. " + exitLabel);
            io.println();
            int choice = io.readIntInRange("Choose an option:", 0, options.size());
            if (choice == 0) {
                return;
            }
            execute(options.get(choice - 1));
        }
    }

    private void execute(MenuOption option) {
        try {
            option.action().run();
        } catch (InputClosedException e) {
            throw e;
        } catch (GymException e) {
            io.error(e.getMessage());
        } catch (RuntimeException e) {
            io.error("Unexpected error: " + e.getMessage());
        }
    }
}
