package ro.fuelflow.client.controllers;

import org.springframework.http.ResponseEntity;
import ro.fuelflow.client.api.CasierApi;
import ro.fuelflow.client.api.dto.livrari.LivrareRequest;
import ro.fuelflow.client.api.dto.livrari.LivrareResponse;
import ro.fuelflow.client.api.dto.livrari.ReceptieOptions;
import ro.fuelflow.client.polling.PollingManager;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.tasks.TaskRunner;
import ro.fuelflow.client.ui.dialogs.ReceptieDialog;
import ro.fuelflow.client.ui.panels.LivrariPanel;

import java.time.LocalDate;

// Leaga formularul de receptie de comenzile existente si istoricul statiei.
public class LivrariController {

    private final LivrariPanel panel;
    private final CasierApi api;
    private final TaskRunner tasks;
    private final PollingManager polling;
    private ReceptieOptions options;

    // ClientApplication injecteaza componentele; controllerul isi creeaza timerul propriu.
    public LivrariController(LivrariPanel panel, CasierApi api,
                             SessionManager sessions, Runnable expired) {

        this.panel = panel;
        this.api = api;
        tasks = new TaskRunner(sessions, panel::setBusy, panel::showStatus, expired);
        polling = new PollingManager(10000, this::refresh);
        panel.onLoad(this::refresh);
        panel.onReceive(this::receive);
    }

    // Navigation activeaza citirea istoricului si a optiunilor.
    public void start() {
        tasks.start();
        polling.start();
    }

    // Navigation opreste timerul si invalideaza formularul la iesire.
    public void stop() {
        polling.stop();
        tasks.stop();
        options = null;
        panel.clearData();
    }

    // Citeste ambele raspunsuri in fundal si completeaza panoul numai daca sunt reusite.
    private void refresh() {
        LocalDate day = panel.day();
        if (day == null) {
            return;
        }

        tasks.load("Lista receptii", () -> readSnapshot(day), snapshot -> {
            options = snapshot.getOptions();
            panel.setReady(true);
            panel.showRows(snapshot.getHistory());
        });
    }

    // Returneaza un rezultat comun catre TaskRunner, pastrand codul HTTP al oricarei citiri refuzate.
    private ResponseEntity<Snapshot> readSnapshot(LocalDate day) {
        ResponseEntity<LivrareResponse[]> history = api.deliveries(day);
        if (!history.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(history.getStatusCode()).build();
        }

        ResponseEntity<ReceptieOptions> choices = api.deliveryOptions();
        if (!choices.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(choices.getStatusCode()).build();
        }

        return ResponseEntity.ok(new Snapshot(history.getBody(), choices.getBody()));
    }

    // Deschide formularul si salveaza toate descarcarile printr-un singur POST.
    private void receive() {
        if (options == null) {
            return;
        }

        polling.stop();
        LivrareRequest request = ReceptieDialog.show(panel, options);

        if (request == null) {
            resumePolling();
            return;
        }

        tasks.run("Receptie livrare", () -> api.receive(request), rows -> {
            panel.setDay(request.getData());
            panel.showRows(rows);
        }, this::resumePolling);
    }

    // Reia polling-ul numai daca panoul receptiilor este inca afisat.
    private void resumePolling() {
        if (tasks.isActive()) {
            polling.start();
        }
    }

    // Date interne pentru o citire; este o clasa Java, nu un record sau o entitate persistenta.
    private static class Snapshot {

        private final LivrareResponse[] history;
        private final ReceptieOptions options;

        // readSnapshot construieste obiectul dupa cele doua GET-uri reusite.
        private Snapshot(LivrareResponse[] history, ReceptieOptions options) {
            this.history = history;
            this.options = options;
        }

        // Returneaza istoricul catre callback-ul Swing.
        public LivrareResponse[] getHistory() {
            return history;
        }

        // Returneaza optiunile catre callback-ul care pregateste formularul.
        public ReceptieOptions getOptions() {
            return options;
        }
    }
}
