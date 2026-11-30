package ro.fuelflow.client.navigation;

import ro.fuelflow.client.ui.MainFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Navigation {
    private static final Logger logger = LoggerFactory.getLogger(Navigation.class);
    private final MainFrame mainFrame;

    public Navigation(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
    }

    public void showLogin() {
        logger.info("Afișare login");
        mainFrame.showPanel("login");
    }

    public void showDashboard() {
        logger.info("Afișare dashboard");
        mainFrame.showPanel("dashboard");
    }
}
