package ro.fuelflow.client.controllers;

import org.springframework.http.ResponseEntity;
import ro.fuelflow.client.api.AdminApi;
import ro.fuelflow.client.api.dto.admin.AdminOptions;
import ro.fuelflow.client.api.dto.admin.RaportResponse.Sectiune;
import ro.fuelflow.client.polling.PollingManager;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.tasks.TaskRunner;
import ro.fuelflow.client.ui.dialogs.PretDialog;
import ro.fuelflow.client.ui.panels.PreturiPanel;

// Citeste preturile si confirma numai tariful introdus de administrator, prin P01/P02 pe server.
public class PreturiController implements ScreenController {

    private final PreturiPanel panel;
    private final AdminApi api;
    private final TaskRunner tasks;
    private final PollingManager polling;
    private AdminOptions options;

    // StatieController injecteaza API-ul statiei alese si componentele vizuale.
    public PreturiController(PreturiPanel panel, AdminApi api, SessionManager sessions, Runnable expired) {
        this.panel = panel;
        this.api = api;
        tasks = new TaskRunner(sessions, panel::setBusy, panel::showStatus, expired);
        polling = new PollingManager(15000, this::refresh);
        panel.onFuel(() -> change(false));
        panel.onElectric(() -> change(true));
    }

    // Porneste citirile doar pentru panoul vizibil.
    @Override
    public void start() {
        tasks.start();
        polling.start();
    }

    // Opreste polling-ul si elimina datele sesiunii.
    @Override
    public void stop() {
        polling.stop();
        tasks.stop();
        options = null;
        panel.clearData();
    }

    // Citeste tabelele si optiunile in fundal, fara schimbarea cursorului.
    private void refresh() {
        tasks.load("Lista preturi", this::read, data -> {
            options = data.options;
            panel.showData(data.rows);
        });
    }

    // Uneste rezultatele celor doua GET-uri numai daca ambele au reusit.
    private ResponseEntity<Snapshot> read() {
        var rows = api.prices();
        if (!rows.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(rows.getStatusCode()).headers(rows.getHeaders()).build();
        }
        var choices = api.references();
        if (!choices.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(choices.getStatusCode()).headers(choices.getHeaders()).build();
        }
        return ResponseEntity.ok(new Snapshot(rows.getBody(), choices.getBody()));
    }

    // Pregateste tariful si data, apoi trimite un singur POST dupa confirmarea formularului.
    private void change(boolean electric) {
        if (options == null) {
            return;
        }
        polling.stop();
        var request = PretDialog.show(panel, options, electric, panel.selected());
        if (request == null) {
            resumePolling();
            return;
        }
        tasks.run("Schimbare pret", () -> api.changePrice(request), panel::showData, this::resumePolling);
    }

    // Reia citirea numai pentru panoul ramas vizibil.
    private void resumePolling() {
        if (tasks.isActive()) {
            polling.start();
        }
    }

    // Rezultatul local al citirilor, fara un alt DTO HTTP.
    private static class Snapshot {
        private final Sectiune[] rows;
        private final AdminOptions options;

        // Metoda read creeaza obiectul consumat pe firul Swing.
        private Snapshot(Sectiune[] rows, AdminOptions options) {
            this.rows = rows;
            this.options = options;
        }
    }
}
