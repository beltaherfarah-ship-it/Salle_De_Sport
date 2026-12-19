package SalleDeSport.console;

public class NotificationMenu implements Menu {

    private final ConsoleIO io;
    private final MenuRunner runner;
    private final TablePrinter printer;
    private final NotificationService notificationService;

    public NotificationMenu(ConsoleIO io, MenuRunner runner, TablePrinter printer,
                            NotificationService notificationService) {
        this.io = io;
        this.runner = runner;
        this.printer = printer;
        this.notificationService = notificationService;
    }

    @Override
    public String getTitle() {
        return "Notification Management";
    }

    @Override
    public void open() {
        runner.run("NOTIFICATION MANAGEMENT", List.of(
                new MenuOption("Display notification history", this::displayHistory),
                new MenuOption("Display notifications of a member", this::displayMemberHistory),
                new MenuOption("Display notification channels", this::displayChannels),
                new MenuOption("Enable / disable a channel", this::toggleChannel)
        ), "Back to main menu");
    }

    private void displayHistory() {
        io.section("Notification history (most recent first)");
        printer.notifications(notificationService.getHistory());
    }

    private void displayMemberHistory() {
        int memberId = io.readInt("Member ID:");
        io.section("Notifications of member #" + memberId);
        printer.notifications(notificationService.getHistoryForMember(memberId));
    }

    private void displayChannels() {
        io.section("Notification channels (observers)");
        for (Map.Entry<NotificationChannel, Boolean> entry : notificationService.getChannelStatus().entrySet()) {
            io.println("  " + entry.getKey() + " : " + (entry.getValue() ? "ENABLED" : "disabled"));
        }
    }

    private void toggleChannel() {
        displayChannels();
        NotificationChannel channel = io.readChoice("Channel to enable/disable:", NotificationChannel.values(),
                NotificationChannel::name);
        if (notificationService.isEnabled(channel)) {
            notificationService.disable(channel);
            io.success(channel + " notifications disabled (observer detached).");
        } else {
            notificationService.enable(channel);
            io.success(channel + " notifications enabled (observer attached).");
        }
    }
}
