package SalleDeSport.console;

import java.util.List;

public class MainMenu {
}

/**
 * Main menu of the application. It knows nothing about the submenus except the
 * {@link Menu} interface (Dependency Inversion + Open/Closed).
 */
public class MainMenu implements Menu {

    private final MenuRunner runner;
    private final List<Menu> submenus;

    public MainMenu(MenuRunner runner, List<Menu> submenus) {
        this.runner = runner;
        this.submenus = List.copyOf(submenus);
    }

    @Override
    public String getTitle() {
        return "GYM MANAGEMENT SYSTEM";
    }

    @Override
    public void open() {
        List<MenuOption> options = submenus.stream()
                .map(menu -> new MenuOption(menu.getTitle(), menu::open))
                .toList();
        runner.run(getTitle(), options, "Exit");
    }
}
