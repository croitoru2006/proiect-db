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

// Executa cererile HTTP in fundal; controller-ele il creeaza si primesc rezultatele pe firul Swing.
public class TaskRunner {

    private static final Logger logger = LoggerFactory.getLogger(TaskRunner.class);

    private final SessionManager sessions;
    private final Consumer<Boolean> setBusy;
    private final Consumer<String> showStatus;
    private final Runnable sessionExpired;

    private boolean active;
    private boolean busy;
    private int version;

    // Callback-urile apartin panoului; sessions poate fi null la simulatorul fara autentificare.
    public TaskRunner(SessionManager sessions,
                      Consumer<Boolean> setBusy,
                      Consumer<String> showStatus,
                      Runnable sessionExpired) {

        this.sessions = sessions;
        this.setBusy = setBusy;
        this.showStatus = showStatus;
        this.sessionExpired = sessionExpired;
    }

    // Activeaza lucrul cand navigarea afiseaza panoul; nu porneste singur cereri.
    public void start() {
        active = true;
        version++;
        setBusy.accept(busy);
    }

    // Invalideaza rezultatele intarziate cand utilizatorul navigheaza sau se delogheaza.
    public void stop() {
        active = false;
        version++;
    }

    // Spune controllerului daca poate reporni polling-ul dupa un dialog.
    public boolean isActive() {
        return active;
    }

    // Executa o citire simpla; controllerul nu are o operatie suplimentara la final.
    public <T> void load(String operation, Supplier<ResponseEntity<T>> action, Consumer<T> success) {
        execute(operation, action, success, () -> {
        }, false);
    }

    // Returneaza rezultatul prin success pe Swing; finished reporneste polling-ul dupa operatii.
    public <T> void run(String operation,
                        Supplier<ResponseEntity<T>> action,
                        Consumer<T> success,
                        Runnable finished) {

        execute(operation, action, success, finished, true);
    }

    // O operatie confirmata trebuie procesata pentru aceeasi sesiune chiar dupa schimbarea panoului.
    private <T> void execute(String operation,
                             Supplier<ResponseEntity<T>> action,
                             Consumer<T> success,
                             Runnable finished,
                             boolean operationResult) {

        if (!active || busy) {
            return;
        }

        int requestVersion = version;
        Session requestSession = sessions == null ? null : sessions.getSession();
        String prefix = operation.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]", "");
        String flow = prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
        busy = true;
        setBusy.accept(true);

        new SwingWorker<ResponseEntity<T>, Void>() {
            // Swing executa HTTP-ul pe un fir separat, cu ID-ul folosit si in logurile serverului.
            @Override
            protected ResponseEntity<T> doInBackground() {
                try (MDC.MDCCloseable ignored = MDC.putCloseable("flow", flow)) {
                    logger.debug("Pornire {}", operation);
                    return action.get();
                }
            }

            // Swing primeste rezultatul; cele doua catch-uri sunt cerute de SwingWorker.get().
            @Override
            protected void done() {
                boolean sameSession = sessions == null || sessions.getSession() == requestSession;
                boolean current = active && requestVersion == version && sameSession;

                try (MDC.MDCCloseable ignored = MDC.putCloseable("flow", flow)) {
                    try {
                        if (!sameSession || (!current && !operationResult)) {
                            return;
                        }

                        ResponseEntity<T> response = get();

                        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                            success.accept(response.getBody());
                        } else {
                            showStatus.accept(operation + " nu a reusit (HTTP "
                                    + response.getStatusCode().value() + "). Verifica logurile.");

                            int status = response.getStatusCode().value();
                            if (requestSession != null && (status == 401 || status == 403)) {
                                sessionExpired.run();
                            }
                        }
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                        logger.warn("{} intrerupt", operation);
                    } catch (ExecutionException exception) {
                        logger.error("{} nereusit", operation, exception.getCause());
                        showStatus.accept(operation + " nu a reusit. Verifica logurile.");
                    } finally {
                        busy = false;

                        if (active) {
                            setBusy.accept(false);
                            if (current) {
                                finished.run();
                            }
                        }
                    }
                }
            }
        }.execute();
    }
}
