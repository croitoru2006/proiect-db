package ro.fuelflow.client.navigation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ro.fuelflow.client.models.Session;
import ro.fuelflow.client.ui.MainFrame;
import ro.fuelflow.client.ui.panels.CasierPanel;

import java.util.HashMap;
import java.util.Map;

// Schimba panoul vizibil si porneste/opreste controllerul lui; ClientApplication il creeaza manual.
public class Navigation {

    private static final Logger logger = LoggerFactory.getLogger(Navigation.class);

    private final MainFrame frame;
    private final Map<String, Runnable> onEnter = new HashMap<>();
    private final Map<String, Runnable> onExit = new HashMap<>();
    private CasierPanel cashier;
    private String current;

    // Primeste fereastra care detine CardLayout-ul principal.
    public Navigation(MainFrame frame) {
        this.frame = frame;
    }

    // Leaga actiunile controllerului, fara ca navigarea sa cunoasca regulile de vanzare.
    public void register(String name, Runnable start, Runnable stop) {
        onEnter.put(name, start);
        onExit.put(name, stop);
    }

    // Retine panoul creat pentru noua sesiune; vechea sesiune nu este reutilizata.
    public void setCashier(CasierPanel panel) {
        cashier = panel;
    }

    // Afiseaza autentificarea si activeaza controllerul formularului.
    public void showLogin() {
        if ("login".equals(current)) {
            return;
        }

        stopCurrent();
        current = "login";
        frame.showPanel("login");
        run(onEnter.get(current));
        logger.info("Afisare login");
    }

    // Dupa loginul casierului se intra direct in lista de vanzari.
    public void showCashier(Session session) {
        cashier.showSession(session);
        showSection("vanzari");
    }

    // Schimba sectiunea, oprind polling-ul vechi inainte de pornirea celui nou.
    public void showSection(String name) {
        if (name.equals(current)) {
            return;
        }

        stopCurrent();
        current = name;
        frame.showPanel("casier");
        cashier.showSection(name);
        run(onEnter.get(name));
        logger.info("Afisare sectiune {}", name);
    }

    // Opreste controllerul vizibil la navigare, logout sau inchiderea ferestrei.
    public void stopCurrent() {
        run(onExit.get(current));
    }

    // Executa un callback inregistrat, daca acel panou are controller.
    private void run(Runnable callback) {
        if (callback != null) {
            callback.run();
        }
    }
}
