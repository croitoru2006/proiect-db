package ro.fuelflow.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ro.fuelflow.client.api.ApiClient;
import ro.fuelflow.client.api.AuthApi;
import ro.fuelflow.client.controllers.LoginPanelController;
import ro.fuelflow.client.navigation.Navigation;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.ui.MainFrame;
import ro.fuelflow.client.ui.panels.DashboardPanel;
import ro.fuelflow.client.ui.panels.LoginPanel;
import ro.fuelflow.client.exceptions.ClientExceptionHandler;

import javax.swing.*;


public class ClientApplication {
    //logger
    private static final Logger logger = LoggerFactory.getLogger(ClientApplication.class);
    private final ClientExceptionHandler clientExceptionHandler = new ClientExceptionHandler();

    private MainFrame mainFrame;
    private Navigation navigation;
    private SessionManager sessionManager;
    private ApiClient apiClient;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ClientApplication application = new ClientApplication();
            try {
                application.start();
            } catch (RuntimeException e) {
                String message = application.clientExceptionHandler.handle("Pornire client", e);
                JOptionPane.showMessageDialog(null, message, "FuelFlow", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public void start() {
        logger.info("Pornire client");

        sessionManager = new SessionManager();
        apiClient = new ApiClient(sessionManager);
        mainFrame = new MainFrame();
        navigation = new Navigation(mainFrame);

        initLogin();
        initDashboard();

        navigation.showLogin();
        mainFrame.setVisible(true);
        logger.info("Client pregătit");
    }

    private void initLogin() {
        logger.debug("Inițializare login");

        LoginPanel loginPanel = new LoginPanel();
        AuthApi authApi = new AuthApi(apiClient);
        new LoginPanelController(loginPanel,
                authApi,
                sessionManager,
                navigation,
                clientExceptionHandler);

        mainFrame.addPanel("login", loginPanel);
    }

    private void initDashboard() {
        logger.debug("Inițializare dashboard");
        DashboardPanel dashboardPanel = new DashboardPanel();
        //fara api momentan
        mainFrame.addPanel("dashboard", dashboardPanel);
    }
}
