package ro.fuelflow.client.controllers;

import org.springframework.http.ResponseEntity;
import ro.fuelflow.client.api.AdminApi;
import ro.fuelflow.client.api.dto.admin.AdminOptions;
import ro.fuelflow.client.api.dto.admin.TabelResponse;
import ro.fuelflow.client.polling.PollingManager;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.tasks.TaskRunner;
import ro.fuelflow.client.ui.dialogs.AdministrareForms;
import ro.fuelflow.client.ui.panels.AdministrarePanel;

import java.util.Map;

// Leaga formularele de administrare de API; categoria se alege in panou, nu prin SQL generat.
public class AdministrareController implements ScreenController {

    private final AdministrarePanel panel;
    private final AdminApi api;
    private final SessionManager sessions;
    private final TaskRunner tasks;
    private final PollingManager polling;
    private final Runnable changed;
    private AdminOptions options;

    // StatieController injecteaza componentele si recitirea selectorului de statie dupa modificari.
    public AdministrareController(AdministrarePanel panel, AdminApi api, SessionManager sessions, Runnable expired, Runnable changed) {
        this.panel = panel;
        this.api = api;
        this.sessions = sessions;
        this.changed = changed;
        tasks = new TaskRunner(sessions, panel::setBusy, panel::showStatus, expired);
        polling = new PollingManager(15000, this::refresh);
        panel.onLoad(this::refresh);
        panel.onCreate(() -> edit(false));
        panel.onEdit(() -> edit(true));
    }

    // Porneste citirea atunci cand Navigation afiseaza administrarea.
    @Override
    public void start() {
        tasks.start();
        polling.start();
    }

    // Opreste polling-ul si elimina datele vechii sesiuni.
    @Override
    public void stop() {
        polling.stop();
        tasks.stop();
        options = null;
        panel.clearData();
    }

    // Citeste tabelul si referintele in fundal, pastrand categoria cererii.
    private void refresh() {
        if (!panel.available()) {
            panel.showStatus("Alege o stație din antet pentru echipamente.");
            return;
        }
        String resource = panel.resource();
        tasks.load("Administrare " + resource, () -> read(resource), snapshot -> {
            if (resource.equals(panel.resource())) {
                options = snapshot.options;
                panel.showData(snapshot.rows);
            }
        });
    }

    // Pastreaza codul HTTP daca unul dintre cele doua GET-uri este refuzat.
    private ResponseEntity<Snapshot> read(String resource) {
        var rows = api.table(resource);
        if (!rows.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(rows.getStatusCode()).headers(rows.getHeaders()).build();
        }
        var choices = api.references();
        if (!choices.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(choices.getStatusCode()).headers(choices.getHeaders()).build();
        }
        return ResponseEntity.ok(new Snapshot(rows.getBody(), choices.getBody()));
    }

    // Deschide formularul simplu al categoriei si trimite DTO-ul confirmat de utilizator.
    private void edit(boolean existing) {
        if (options == null) {
            return;
        }
        Map<String, String> row = existing ? panel.selected() : Map.of();
        if (existing && row.isEmpty()) {
            return;
        }
        String resource = panel.resource();
        long id = existing ? Long.parseLong(row.get("id")) : 0;
        polling.stop();
        Object request = AdministrareForms.show(panel, resource, existing ? "Modifică înregistrarea" : "Adaugă înregistrare", row, options, sessions.getSession().getStationId());
        if (request == null) {
            resumePolling();
            return;
        }
        tasks.run("Salvare " + resource, () -> api.save(resource, id, request), result -> {
            panel.showData(result);
            changed.run();
        }, this::resumePolling);
    }

    // Reia citirea numai pentru panoul inca vizibil.
    private void resumePolling() {
        if (tasks.isActive()) {
            polling.start();
        }
    }

    // Date interne ale celor doua citiri, fara un DTO suplimentar in protocolul HTTP.
    private static class Snapshot {
        private final TabelResponse rows;
        private final AdminOptions options;

        // Metoda read construieste rezultatul, iar callback-ul Swing il afiseaza.
        private Snapshot(TabelResponse rows, AdminOptions options) {
            this.rows = rows;
            this.options = options;
        }
    }
}
