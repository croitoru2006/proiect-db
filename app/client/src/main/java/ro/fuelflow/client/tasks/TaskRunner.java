package ro.fuelflow.client.tasks;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import ro.fuelflow.client.models.Session;
import ro.fuelflow.client.session.SessionManager;

import javax.swing.SwingWorker;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;

// Executa HTTP in fundal si livreaza rezultatele pe Swing. Starea de mai jos apartine doar EDT-ului.
public class TaskRunner {
    private static final Logger logger = LoggerFactory.getLogger(TaskRunner.class);

    private final SessionManager sessions;
    private final Consumer<Boolean> setBusy;
    private final Consumer<String> showStatus;
    private final Runnable sessionExpired;
    private boolean active;
    private boolean reading;
    private boolean writing;
    private Runnable pendingRead;
    private int version;

    public TaskRunner(SessionManager sessions, Consumer<String> showStatus, Runnable sessionExpired) {
        this(sessions, busy -> {
        }, showStatus, sessionExpired);
    }

    // sessions este null numai pentru operatiile anonime ale simulatorului.
    public TaskRunner(SessionManager sessions, Consumer<Boolean> setBusy,
                      Consumer<String> showStatus, Runnable sessionExpired) {
        this.sessions = sessions;
        this.setBusy = setBusy;
        this.showStatus = showStatus;
        this.sessionExpired = sessionExpired;
    }

    public void start() {
        active = true;
        version++;
        setBusy.accept(writing);
    }

    public void stop() {
        active = false;
        version++;
        pendingRead = null;
    }

    public boolean isActive() {
        return active;
    }

    // Cel mult o citire HTTP in curs. Daca se cere alta, pastram numai ultima cerere.
    public <T> void load(String operation, Supplier<ResponseEntity<T>> action, Consumer<T> success) {
        if (!active || writing) {
            return;
        }
        if (reading) {
            version++;
            pendingRead = () -> load(operation, action, success);
            return;
        }
        reading = true;
        new RequestTask<>(operation, action, success, () -> {
        }, false).execute();
    }

    // O actiune a utilizatorului are prioritate fata de polling si blocheaza alte scrieri.
    public <T> void run(String operation, Supplier<ResponseEntity<T>> action,
                        Consumer<T> success, Runnable finished) {
        if (!active || writing) {
            return;
        }
        version++;
        writing = true;
        pendingRead = null;
        setBusy.accept(true);
        new RequestTask<>(operation, action, success, finished, true).execute();
    }

    // Fiecare cerere retine contextul de la pornire. Nu citeste tokenul unei sesiuni viitoare.
    private class RequestTask<T> extends SwingWorker<ResponseEntity<T>, Void> {
        private final String operation;
        private final Supplier<ResponseEntity<T>> action;
        private final Consumer<T> success;
        private final Runnable finished;
        private final boolean userAction;
        private final int requestVersion = version;
        private final Session requestSession = currentSession();
        private final String flow;

        private RequestTask(String operation, Supplier<ResponseEntity<T>> action,
                            Consumer<T> success, Runnable finished, boolean userAction) {
            this.operation = operation;
            this.action = action;
            this.success = success;
            this.finished = finished;
            this.userAction = userAction;
            String prefix = operation.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]", "");
            flow = prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
        }

        @Override
        protected ResponseEntity<T> doInBackground() {
            try (MDC.MDCCloseable ignored = MDC.putCloseable("flow", flow)) {
                logger.debug("Pornire {}", operation);
                return action.get();
            }
        }

        @Override
        protected void done() {
            boolean sameSession = currentSession() == requestSession;
            boolean currentScreen = active && requestVersion == version && sameSession;

            try (MDC.MDCCloseable ignored = MDC.putCloseable("flow", flow)) {
                try {
                    // Citirile vechi sunt ignorate. O scriere confirmata ramane relevanta in aceeasi sesiune.
                    if (!sameSession || (!currentScreen && !userAction)) {
                        return;
                    }
                    handleResponse(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    logger.warn("{} intrerupt", operation);
                } catch (ExecutionException exception) {
                    logger.error("{} nereusit", operation, exception.getCause());
                    showStatus.accept(operation + " nu a reusit. Verifica logurile.");
                } finally {
                    finishRequest(currentScreen);
                }
            }
        }

        private void handleResponse(ResponseEntity<T> response) {
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                success.accept(response.getBody());
                return;
            }

            String message = response.getHeaders().getFirst("FuelFlow-Message");
            if (message == null) {
                message = operation + " nu a reușit (HTTP " + response.getStatusCode().value() + "). Verifică logurile.";
            }
            showStatus.accept(message);

            int status = response.getStatusCode().value();
            if (requestSession != null && (status == 401 || status == 403)) {
                sessionExpired.run();
            }
        }

        private void finishRequest(boolean currentScreen) {
            if (userAction) {
                writing = false;
            } else {
                reading = false;
            }
            if (!active) {
                return;
            }
            if (userAction) {
                setBusy.accept(false);
            }
            if (currentScreen) {
                finished.run();
            }
            if (!writing && !reading && pendingRead != null) {
                Runnable next = pendingRead;
                pendingRead = null;
                next.run();
            }
        }
    }

    private Session currentSession() {
        if (sessions == null) {
            return null;
        }
        return sessions.getSession();
    }
}
