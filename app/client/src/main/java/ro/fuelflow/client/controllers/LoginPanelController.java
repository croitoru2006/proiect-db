package ro.fuelflow.client.controllers;

import ro.fuelflow.client.api.AuthApi;
import ro.fuelflow.client.api.dto.LoginResponse;
import ro.fuelflow.client.models.Session;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.navigation.Navigation;
import ro.fuelflow.client.ui.panels.LoginPanel;
import ro.fuelflow.client.exceptions.ClientExceptionHandler;
import ro.fuelflow.client.exceptions.JsonException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import javax.swing.SwingWorker;
import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

public class LoginPanelController {

    private static final Logger logger = LoggerFactory.getLogger(LoginPanelController.class);

    private final LoginPanel loginPanel;
    private final AuthApi authApi;
    private final SessionManager sessionManager;
    private final Navigation navigation;
    private final ClientExceptionHandler exceptionHandler;

    public LoginPanelController(LoginPanel loginPanel, AuthApi authApi, SessionManager sessionManager,
                                Navigation navigation, ClientExceptionHandler exceptionHandler) {

        this.loginPanel = loginPanel;
        this.authApi = authApi;
        this.sessionManager = sessionManager;
        this.navigation = navigation;
        this.exceptionHandler = Objects.requireNonNull(exceptionHandler, "ClientExceptionHandler trebuie inițializat");

        initListeners();
    }

    private void initListeners() {
        loginPanel.addLoginListener(e -> login());
    }

    private void login() {
        String flowId = "login-" + UUID.randomUUID().toString().substring(0, 8);
        try (MDC.MDCCloseable ignored = MDC.putCloseable("flow", flowId)) {
            logger.info("Început autentificare");
            String username = loginPanel.getUsername().trim();
            char[] password = loginPanel.getPassword();

            if (username.isBlank()) {
                Arrays.fill(password, '\0');
                logger.info("Validare oprită: lipsește utilizatorul");
                loginPanel.showMessage("Introdu numele de utilizator.");
                loginPanel.focusUsername();
                return;
            }
            if (password.length == 0) {
                logger.info("Validare oprită: lipsește parola");
                loginPanel.showMessage("Introdu parola.");
                loginPanel.focusPassword();
                return;
            }

            loginPanel.setLoginEnabled(false);
            loginPanel.showMessage("Se realizează autentificarea...");
            SwingWorker<LoginResponse, Void> worker = new SwingWorker<>() {
                @Override
                protected LoginResponse doInBackground() {
                    try (MDC.MDCCloseable ignored = MDC.putCloseable("flow", flowId)) {
                        return authApi.login(username, new String(password));
                    } finally {
                        Arrays.fill(password, '\0');
                    }
                }

                @Override
                protected void done() {
                    try (MDC.MDCCloseable ignored = MDC.putCloseable("flow", flowId)) {
                        try {
                            handleLoginSuccess(get());
                        } catch (ExecutionException e) {
                            Throwable cause = e.getCause();
                            handleLoginFailure(cause instanceof Exception ex ? ex : e);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            handleLoginFailure(e);
                        } catch (RuntimeException e) {
                            handleLoginFailure(e);
                        } finally {
                            loginPanel.clearPassword();
                            loginPanel.setLoginEnabled(true);
                        }
                    }
                }
            };
            worker.execute();
        }
    }

    private void handleLoginSuccess(LoginResponse response) {

        if (response == null || response.getToken() == null
                || response.getToken().isBlank()) {
            throw new JsonException("Răspunsul de autentificare este incomplet.", "/api/auth/login");
        }

        Session session = new Session(
                response.getToken(),
                response.getUserId(),
                response.getUsername(),
                response.getRole(),
                response.getStationId()
        );

        sessionManager.startSession(session);

        loginPanel.showMessage(" ");

        logger.info("Autentificare reușită");

        navigation.showDashboard();
    }

    private void handleLoginFailure(Exception e) {

        loginPanel.showMessage(exceptionHandler.handle("Autentificare", e));
        loginPanel.focusPassword();
    }
}
