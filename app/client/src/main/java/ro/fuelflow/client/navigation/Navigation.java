package ro.fuelflow.client.navigation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ro.fuelflow.client.controllers.ScreenController;
import ro.fuelflow.client.models.Session;
import ro.fuelflow.client.ui.MainFrame;
import ro.fuelflow.client.ui.panels.StatiePanel;

import java.util.HashMap;
import java.util.Map;

// Navigator: afiseaza ecranul si gestioneaza ciclul start/stop al controllerului sau.
public class Navigation {
    private static final Logger logger = LoggerFactory.getLogger(Navigation.class);

    private final MainFrame frame;
    private final Map<String, ScreenController> controllers = new HashMap<>();
    private StatiePanel workplace;
    private String current;

    public Navigation(MainFrame frame) {
        this.frame = frame;
    }

    public void register(String name, ScreenController controller) {
        controllers.put(name, controller);
    }

    // Elimina referintele la controllerele sesiunii anterioare; loginul ramane disponibil.
    public void clearWorkplace() {
        stopCurrent();
        controllers.keySet().removeIf(name -> !"login".equals(name));
        workplace = null;
    }

    public void setWorkplace(StatiePanel panel) {
        workplace = panel;
    }

    public void showLogin() {
        if ("login".equals(current)) {
            return;
        }
        stopCurrent();
        current = "login";
        frame.showPanel("login");
        controllers.get(current).start();
        logger.info("Afisare login");
    }

    public void showWorkplace(Session session) {
        workplace.showSession(session);
        if (session.canManage()) {
            showSection("dashboard");
        } else {
            showSection("vanzari");
        }
    }

    public void showSection(String name) {
        if (name.equals(current)) {
            return;
        }
        stopCurrent();
        current = name;
        frame.showPanel("statie");
        workplace.showSection(name);
        controllers.get(name).start();
        logger.info("Afisare sectiune {}", name);
    }

    public void stopCurrent() {
        ScreenController controller = controllers.get(current);
        if (controller != null) {
            controller.stop();
        }
        current = null;
    }
}
