package ro.fuelflow.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ro.fuelflow.client.api.ApiClient;
import ro.fuelflow.client.api.AuthApi;
import ro.fuelflow.client.api.CasierApi;
import ro.fuelflow.client.controllers.*;
import ro.fuelflow.client.models.Session;
import ro.fuelflow.client.navigation.Navigation;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.simulator.SimulatorApplication;
import ro.fuelflow.client.simulator.SimulatorFrame;
import ro.fuelflow.client.ui.MainFrame;
import ro.fuelflow.client.ui.panels.*;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.SwingUtilities;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// Construieste si leaga componentele desktop; injectia clientului este explicita prin constructori.
public class ClientApplication {

    private static final Logger logger = LoggerFactory.getLogger(ClientApplication.class);

    private MainFrame mainFrame;
    private Navigation navigation;
    private SessionManager sessions;
    private LoginPanel loginPanel;
    private SimulatorFrame simulator;

    // Porneste interfata pe firul Swing, fara server Spring Boot in procesul desktop.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientApplication().start());
    }

    // Creeaza serviciile locale si formularul initial; nu construieste panouri manager/admin.
    public void start() {
        logger.info("Pornire client FuelFlow");
        UiStyle.install();
        sessions = new SessionManager();
        mainFrame = new MainFrame();
        navigation = new Navigation(mainFrame);
        initLogin();

        mainFrame.addWindowListener(new WindowAdapter() {
            // Opreste polling-ul inainte de inchiderea procesului desktop.
            @Override
            public void windowClosing(WindowEvent event) {
                navigation.stopCurrent();
                logger.info("Inchidere client FuelFlow");
            }
        });

        navigation.showLogin();
        mainFrame.setVisible(true);
    }

    // Creeaza manual dependentele loginului; simulatorul nu are buton in acest ecran.
    private void initLogin() {
        loginPanel = new LoginPanel();
        AuthApi authApi = new AuthApi(new ApiClient());
        LoginPanelController controller = new LoginPanelController(loginPanel, authApi, sessions, this::openCashier);

        navigation.register("login", controller::start, controller::stop);
        mainFrame.addPanel("login", loginPanel);
    }

    // Creeaza o zona noua pentru casier, cu un ApiClient fixat pe tokenul sesiunii sale.
    private void openCashier(Session session) {
        CasierApi api = new CasierApi(new ApiClient(session));
        CasierPanel workspace = new CasierPanel();
        VanzariPanel sales = new VanzariPanel();
        BonuriPanel receipts = new BonuriPanel();
        IncidentePanel incidents = new IncidentePanel();
        LivrariPanel deliveries = new LivrariPanel();
        Runnable expired = () -> logout("Sesiunea nu mai este validă. Autentifică-te din nou.");

        VanzariController salesController = new VanzariController(sales, api, sessions, expired);
        BonuriController receiptsController = new BonuriController(
                receipts, api, sessions, expired, sales::markReturned);
        IncidenteController incidentsController = new IncidenteController(incidents, api, sessions, expired);
        LivrariController deliveriesController = new LivrariController(deliveries, api, sessions, expired);

        workspace.addSection("vanzari", sales);
        workspace.addSection("bonuri", receipts);
        workspace.addSection("incidente", incidents);
        workspace.addSection("livrari", deliveries);
        workspace.onSection(navigation::showSection);
        workspace.onLogout(() -> logout(" "));
        workspace.onSimulator(this::openSimulator);

        navigation.setCashier(workspace);
        navigation.register("vanzari", salesController::start, salesController::stop);
        navigation.register("bonuri", receiptsController::start, receiptsController::stop);
        navigation.register("incidente", incidentsController::start, incidentsController::stop);
        navigation.register("livrari", deliveriesController::start, deliveriesController::stop);

        mainFrame.addPanel("casier", workspace);
        navigation.showCashier(session);
    }

    // Opreste controllerul curent, sterge sesiunea si readuce formularul fara parola.
    private void logout(String message) {
        navigation.showLogin();
        sessions.clearSession();
        loginPanel.clearPassword();
        loginPanel.showMessage(message);
    }

    // Refoloseste aceeasi fereastra auxiliara; butonul este prezent numai in panoul casierului.
    private void openSimulator() {
        if (simulator == null || !simulator.isDisplayable()) {
            simulator = SimulatorApplication.open();
        } else {
            simulator.setVisible(true);
            simulator.toFront();
        }
    }

    // De implementat: navigarea si functionalitatile managerului si administratorului.
}
