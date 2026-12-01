package ro.fuelflow.client.controllers;

import ro.fuelflow.client.api.CasierApi;
import ro.fuelflow.client.polling.PollingManager;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.tasks.TaskRunner;
import ro.fuelflow.client.ui.panels.IncidentePanel;

// Controleaza doar citirea incidentelor; raportarea se porneste din selectia de vanzari.
public class IncidenteController {

    private final IncidentePanel panel;
    private final CasierApi api;
    private final TaskRunner tasks;
    private final PollingManager polling;

    // ClientApplication injecteaza panoul, API-ul sesiunii si actiunea de expirare.
    public IncidenteController(IncidentePanel panel, CasierApi api,
                               SessionManager sessions, Runnable expired) {

        this.panel = panel;
        this.api = api;
        tasks = new TaskRunner(sessions, panel::setBusy, panel::showStatus, expired);
        polling = new PollingManager(5000, this::refresh);
    }

    // Navigation porneste citirea periodica la afisare.
    public void start() {
        tasks.start();
        polling.start();
    }

    // Navigation opreste citirea cand panoul nu mai este vizibil.
    public void stop() {
        polling.stop();
        tasks.stop();
        panel.clearData();
    }

    // Trimite rezultatul GET catre tabelul consultabil.
    private void refresh() {
        tasks.load("Lista incidente", api::incidents, panel::showRows);
    }
}
