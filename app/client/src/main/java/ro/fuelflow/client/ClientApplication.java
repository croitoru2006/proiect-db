package ro.fuelflow.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ro.fuelflow.client.api.ApiClient;
import ro.fuelflow.client.api.AuthApi;
import ro.fuelflow.client.api.dto.admin.AdminOptions;
import ro.fuelflow.client.controllers.LoginPanelController;
import ro.fuelflow.client.controllers.StatieController;
import ro.fuelflow.client.models.Session;
import ro.fuelflow.client.navigation.Navigation;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.simulator.SimulatorApplication;
import ro.fuelflow.client.simulator.SimulatorFrame;
import ro.fuelflow.client.ui.MainFrame;
import ro.fuelflow.client.ui.panels.LoginPanel;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.SwingUtilities;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Objects;

// Asambleaza dependentele comune si coordoneaza loginul, logoutul si schimbarea statiei.
public class ClientApplication {
    private static final Logger logger = LoggerFactory.getLogger(ClientApplication.class);

    private MainFrame mainFrame;
    private Navigation navigation;
    private SessionManager sessions;
    private LoginPanel loginPanel;
    private StatieController workplace;
    private SimulatorFrame simulator;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientApplication().start());
    }

    // Obiectele comune sunt create aici, in ordinea dependentelor.
    public void start() {
        logger.info("Pornire client FuelFlow");
        UiStyle.install();
        sessions = new SessionManager();
        mainFrame = new MainFrame();
        navigation = new Navigation(mainFrame);

        ApiClient loginHttp = new ApiClient();
        AuthApi authApi = new AuthApi(loginHttp);
        loginPanel = new LoginPanel();
        LoginPanelController loginController = new LoginPanelController(
                loginPanel, authApi, sessions, this::openWorkplace);
        navigation.register("login", loginController);
        mainFrame.addPanel("login", loginPanel);

        mainFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                closeWorkplace();
                logger.info("Inchidere client FuelFlow");
            }
        });
        navigation.showLogin();
        mainFrame.setVisible(true);
    }

    // Controllerul loginului livreaza identitatea; aplicatia detine modificarile sesiunii.
    private void openWorkplace(Session session) {
        closeWorkplace();
        sessions.startSession(session);
        ApiClient sessionHttp = new ApiClient(session);
        workplace = new StatieController(session, sessionHttp, sessions, navigation, this::sessionExpired);
        workplace.getPanel().onLogout(this::logout);
        workplace.getPanel().onSimulator(this::openSimulator);
        workplace.getPanel().onStation(this::switchStation);
        mainFrame.addPanel("statie", workplace.getPanel());
        workplace.open();
    }

    // Contextul nou nu modifica identitatea cererilor deja pornite.
    private void switchStation(AdminOptions.Optiune station) {
        Session current = sessions.getSession();
        Long stationId = station == null ? null : station.getId();
        if (current == null || !current.isAdmin() || Objects.equals(stationId, current.getStationId())) {
            return;
        }
        String stationName = station == null ? "Toată rețeaua" : station.getNume();
        openWorkplace(current.withStation(stationId, stationName));
    }

    private void logout() {
        logout(" ");
    }

    private void sessionExpired() {
        logout("Sesiunea nu mai este validă. Autentifică-te din nou.");
    }

    private void logout(String message) {
        closeWorkplace();
        sessions.clearSession();
        mainFrame.removePanel("statie");
        loginPanel.clearPassword();
        loginPanel.showMessage(message);
        navigation.showLogin();
    }

    private void closeWorkplace() {
        if (workplace != null) {
            workplace.close();
            workplace = null;
        } else {
            navigation.stopCurrent();
        }
    }

    private void openSimulator() {
        if (simulator == null || !simulator.isDisplayable()) {
            simulator = SimulatorApplication.open();
        } else {
            simulator.setVisible(true);
            simulator.toFront();
        }
    }
}
