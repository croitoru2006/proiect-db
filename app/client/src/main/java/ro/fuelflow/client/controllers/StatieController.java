package ro.fuelflow.client.controllers;

import ro.fuelflow.client.api.*;
import ro.fuelflow.client.models.Session;
import ro.fuelflow.client.navigation.Navigation;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.tasks.TaskRunner;
import ro.fuelflow.client.ui.panels.*;

import javax.swing.JPanel;

// Asambleaza zona unei sesiuni. Navigation gestioneaza separat controllerul fiecarui ecran.
public class StatieController {
    private final Session session;
    private final SessionManager sessions;
    private final Navigation navigation;
    private final Runnable expired;
    private final StatiePanel panel;
    private final AdminApi adminApi;
    private final TaskRunner headerTasks;

    // Constructorul leaga toate componentele o singura data, fara sa porneasca cereri HTTP.
    public StatieController(Session session, ApiClient http, SessionManager sessions,
                            Navigation navigation, Runnable expired) {
        this.session = session;
        this.sessions = sessions;
        this.navigation = navigation;
        this.expired = expired;
        panel = new StatiePanel(session.getRole());
        panel.onSection(navigation::showSection);

        CasierApi casierApi = new CasierApi(http);
        ManagerApi managerApi = null;
        if (session.canManage()) {
            managerApi = new ManagerApi(http, session.isAdmin());
        }

        createCashierScreens(casierApi, managerApi);
        if (session.canManage()) {
            createManagerScreens(managerApi);
        }

        if (session.isAdmin()) {
            adminApi = new AdminApi(http);
            headerTasks = new TaskRunner(sessions, panel::showMessage, expired);
            createAdminScreens();
        } else {
            adminApi = null;
            headerTasks = null;
        }
    }

    public StatiePanel getPanel() {
        return panel;
    }

    // Afiseaza zona deja construita si activeaza citirea selectorului de statii.
    public void open() {
        navigation.setWorkplace(panel);
        if (headerTasks != null) {
            headerTasks.start();
            reloadStations();
        }
        navigation.showWorkplace(session);
    }

    // Navigation opreste ecranul vizibil; apoi inchidem cererile antetului acestei sesiuni.
    public void close() {
        navigation.clearWorkplace();
        if (headerTasks != null) {
            headerTasks.stop();
        }
    }

    // Acelasi model peste tot: panou, controller cu dependente explicite, inregistrare.
    private void createCashierScreens(CasierApi casierApi, ManagerApi managerApi) {
        VanzariPanel sales = new VanzariPanel();
        VanzariController salesController = new VanzariController(sales, casierApi, sessions, expired);
        addScreen("vanzari", sales, salesController);

        BonuriPanel receipts = new BonuriPanel(session.isAdmin());
        BonuriController receiptsController = new BonuriController(
                receipts, casierApi, sessions, expired, sales::markReturned);
        addScreen("bonuri", receipts, receiptsController);

        IncidentePanel incidents = new IncidentePanel(session.canManage());
        IncidenteController incidentsController = new IncidenteController(
                incidents, casierApi, managerApi, sessions, expired);
        addScreen("incidente", incidents, incidentsController);

        LivrariPanel deliveries = new LivrariPanel();
        LivrariController deliveriesController = new LivrariController(deliveries, casierApi, sessions, expired);
        addScreen("livrari", deliveries, deliveriesController);
    }

    private void createManagerScreens(ManagerApi managerApi) {
        ManagerDashboardPanel dashboard = new ManagerDashboardPanel(session.isAdmin() && !session.hasStation());
        DashboardController dashboardController = new DashboardController(dashboard, managerApi, sessions, expired);
        addScreen("dashboard", dashboard, dashboardController);

        StocuriPanel stocks = new StocuriPanel();
        StocuriController stocksController = new StocuriController(stocks, managerApi, sessions, expired);
        addScreen("stocuri", stocks, stocksController);

        ComenziPanel orders = new ComenziPanel();
        ComenziController ordersController = new ComenziController(orders, managerApi, sessions, expired);
        addScreen("comenzi", orders, ordersController);
    }

    private void createAdminScreens() {
        AdministrarePanel administration = new AdministrarePanel(session.hasStation());
        AdministrareController administrationController = new AdministrareController(
                administration, adminApi, sessions, expired, this::reloadStations);
        addScreen("administrare", administration, administrationController);

        RapoartePanel reports = new RapoartePanel();
        RapoarteController reportsController = new RapoarteController(reports, adminApi, sessions, expired);
        addScreen("rapoarte", reports, reportsController);

        PreturiPanel prices = new PreturiPanel();
        PreturiController pricesController = new PreturiController(prices, adminApi, sessions, expired);
        addScreen("preturi", prices, pricesController);
    }

    private void addScreen(String name, JPanel screen, ScreenController controller) {
        panel.addSection(name, screen);
        navigation.register(name, controller);
    }

    private void reloadStations() {
        headerTasks.load("Statii admin", adminApi::references, options -> {
            panel.showStations(options.getStatii(), session.getStationId());
            panel.showMessage("");
        });
    }
}
