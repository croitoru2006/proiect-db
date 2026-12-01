package ro.fuelflow.client.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ro.fuelflow.client.api.AuthApi;
import ro.fuelflow.client.api.dto.LoginResponse;
import ro.fuelflow.client.models.Session;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.tasks.TaskRunner;
import ro.fuelflow.client.ui.panels.LoginPanel;

import java.util.Arrays;
import java.util.function.Consumer;

// Leaga formularul de autentificare; TaskRunner executa HTTP-ul si logheaza problemele.
public class LoginPanelController {

    private static final Logger logger = LoggerFactory.getLogger(LoginPanelController.class);

    private final LoginPanel panel;
    private final AuthApi api;
    private final SessionManager sessions;
    private final Consumer<Session> onLogin;
    private final TaskRunner tasks;

    // ClientApplication injecteaza manual componentele si metoda care deschide panoul casierului.
    public LoginPanelController(LoginPanel panel, AuthApi api,
                                SessionManager sessions, Consumer<Session> onLogin) {

        this.panel = panel;
        this.api = api;
        this.sessions = sessions;
        this.onLogin = onLogin;
        tasks = new TaskRunner(sessions, busy -> panel.setLoginEnabled(!busy), panel::showMessage, () -> {
        });
        panel.addLoginListener(event -> login());
    }

    // Navigation activeaza formularul cand afiseaza loginul.
    public void start() {
        tasks.start();
        panel.focusUsername();
    }

    // Navigation invalideaza cererile intarziate cand utilizatorul paraseste loginul.
    public void stop() {
        tasks.stop();
    }

    // Valideaza formularul si porneste cererea in fundal, fara catch-uri repetate in controller.
    private void login() {
        String username = panel.getUsername().strip();
        char[] password = panel.getPassword();

        if (username.isEmpty() || password.length == 0) {
            Arrays.fill(password, '\0');
            panel.showMessage("Completează utilizatorul și parola.");
            return;
        }

        panel.showMessage("Se realizează autentificarea...");

        tasks.run("Autentificare", () -> {
            try {
                return api.login(username, new String(password));
            } finally {
                Arrays.fill(password, '\0');
            }
        }, this::authenticated, panel::clearPassword);
    }

    // Creeaza sesiunea pentru casier si o returneaza aplicatiei prin callback.
    private void authenticated(LoginResponse response) {
        if (response.getToken() == null || response.getToken().isBlank()) {
            logger.warn("Raspuns de login fara token");
            panel.showMessage("Răspunsul de autentificare este incomplet.");
            return;
        }

        if (!"CASIER".equals(response.getRole())) {
            // De implementat: interfata managerului si interfata administratorului.
            logger.info("Interfata pentru rolul {} nu este implementata", response.getRole());
            panel.showMessage("Interfața acestui rol va fi implementată ulterior.");
            return;
        }

        if (response.getStationId() == null || response.getStationId() <= 0) {
            logger.warn("Raspuns de login fara statia casierului");
            panel.showMessage("Contul de casier nu are o stație validă.");
            return;
        }

        Session session = new Session(response.getToken(), response.getUserId(), response.getUsername(),
                response.getRole(), response.getStationId(), response.getEmployeeName(), response.getStationName());

        panel.clearPassword();
        panel.showMessage(" ");
        sessions.startSession(session);
        logger.info("Autentificare reusita, statie {}", session.getStationId());
        onLogin.accept(session);
    }
}
