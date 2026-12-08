package ro.fuelflow.client.controllers;

import org.springframework.http.ResponseEntity;
import ro.fuelflow.client.api.ManagerApi;
import ro.fuelflow.client.api.dto.comenzi.ComandaOptions;
import ro.fuelflow.client.api.dto.comenzi.ComandaRequest;
import ro.fuelflow.client.api.dto.comenzi.ComandaResponse;
import ro.fuelflow.client.polling.PollingManager;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.tasks.TaskRunner;
import ro.fuelflow.client.ui.dialogs.ComandaDialog;
import ro.fuelflow.client.ui.panels.ComenziPanel;

import javax.swing.JOptionPane;

// Leaga comenzile managerului de formular, confirmarea anularii si polling-ul fara cereri suprapuse.
public class ComenziController implements ScreenController {

    private final ComenziPanel panel;
    private final ManagerApi api;
    private final TaskRunner tasks;
    private final PollingManager polling;
    private ComandaOptions options;

    // StatieController injecteaza componentele; comenzile au un timer propriu, activ doar in acest panou.
    public ComenziController(ComenziPanel panel, ManagerApi api, SessionManager sessions, Runnable expired) {
        this.panel = panel;
        this.api = api;
        tasks = new TaskRunner(sessions, panel::setBusy, panel::showStatus, expired);
        polling = new PollingManager(10000, this::refresh);
        panel.onCreate(() -> edit(false));
        panel.onEdit(() -> edit(true));
        panel.onCancel(this::cancel);
    }

    // Porneste citirea imediata la afisarea panoului.
    @Override
    public void start() {
        tasks.start();
        polling.start();
    }

    // Opreste timerul si elimina optiunile si datele la iesire.
    @Override
    public void stop() {
        polling.stop();
        tasks.stop();
        options = null;
        panel.clearData();
    }

    // Citeste istoricul si optiunile in acelasi SwingWorker, apoi actualizeaza panoul.
    private void refresh() {
        tasks.load("Lista comenzi", this::read, snapshot -> {
            options = snapshot.options;
            panel.setReady(!options.getFurnizori().isEmpty() && !options.getCarburanti().isEmpty());
            panel.showRows(snapshot.orders);
        });
    }

    // Pastreaza codul HTTP al oricarui refuz, fara exceptii sau handlere personalizate.
    private ResponseEntity<Snapshot> read() {
        ResponseEntity<ComandaResponse[]> history = api.orders();
        if (!history.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(history.getStatusCode()).headers(history.getHeaders()).build();
        }
        ResponseEntity<ComandaOptions> choices = api.options();
        if (!choices.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(choices.getStatusCode()).headers(choices.getHeaders()).build();
        }
        return ResponseEntity.ok(new Snapshot(history.getBody(), choices.getBody()));
    }

    // Pregateste o comanda noua sau modifica selectia eligibila; serverul verifica din nou la salvare.
    private void edit(boolean existing) {
        ComandaResponse selected = existing ? panel.selected() : null;
        if (options == null || (existing && (selected == null || !selected.isModificabila()))) {
            return;
        }
        polling.stop();
        ComandaRequest request = ComandaDialog.show(panel, options, selected);
        if (request == null) {
            resumePolling();
            return;
        }
        if (existing) {
            tasks.run("Modificare comanda", () -> api.update(selected.getId(), request), panel::showRows, this::resumePolling);
        } else {
            tasks.run("Plasare comanda", () -> api.create(request), panel::showRows, this::resumePolling);
        }
    }

    // Cere confirmare si anuleaza comanda doar daca nu are inca receptii.
    private void cancel() {
        ComandaResponse selected = panel.selected();
        if (selected == null || !selected.isModificabila()) {
            return;
        }
        polling.stop();
        int answer = JOptionPane.showConfirmDialog(panel, "Anulezi comanda #" + selected.getId() + "?",
                "Anulare comandă", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            resumePolling();
            return;
        }
        tasks.run("Anulare comanda", () -> api.cancel(selected.getId()), panel::showRows, this::resumePolling);
    }

    // Reia timerul numai daca utilizatorul este inca in panoul de comenzi.
    private void resumePolling() {
        if (tasks.isActive()) {
            polling.start();
        }
    }

    // Rezultatul local al celor doua GET-uri, fara a introduce un DTO suplimentar in protocolul HTTP.
    private static class Snapshot {

        private final ComandaResponse[] orders;
        private final ComandaOptions options;

        // Metoda read construieste obiectul, iar callback-ul Swing ii citeste datele.
        private Snapshot(ComandaResponse[] orders, ComandaOptions options) {
            this.orders = orders;
            this.options = options;
        }
    }
}
