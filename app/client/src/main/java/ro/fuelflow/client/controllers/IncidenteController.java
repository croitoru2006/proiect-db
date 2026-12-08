package ro.fuelflow.client.controllers;

import ro.fuelflow.client.api.CasierApi;
import ro.fuelflow.client.api.ManagerApi;
import ro.fuelflow.client.polling.PollingManager;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.tasks.TaskRunner;
import ro.fuelflow.client.ui.panels.IncidentePanel;

// Citeste incidentele si leaga schimbarea starii pentru manager; raportarea se porneste din Vanzari.
public class IncidenteController implements ScreenController {

    private final IncidentePanel panel;
    private final CasierApi api;
    private final ManagerApi managerApi;
    private final TaskRunner tasks;
    private final PollingManager polling;

    // StatieController injecteaza panoul, API-ul sesiunii si actiunea de expirare.
    public IncidenteController(IncidentePanel panel, CasierApi api, ManagerApi managerApi,
                               SessionManager sessions, Runnable expired) {

        this.panel = panel;
        this.api = api;
        this.managerApi = managerApi;
        tasks = new TaskRunner(sessions, panel::setBusy, panel::showStatus, expired);
        polling = new PollingManager(5000, this::refresh);
        panel.onChangeState(this::changeState);
    }

    // Navigation porneste citirea periodica la afisare.
    @Override
    public void start() {
        tasks.start();
        polling.start();
    }

    // Navigation opreste citirea cand panoul nu mai este vizibil.
    @Override
    public void stop() {
        polling.stop();
        tasks.stop();
        panel.clearData();
    }

    // Trimite rezultatul GET catre tabelul consultabil.
    private void refresh() {
        tasks.load("Lista incidente", api::incidents, panel::showRows);
    }

    // Numai sesiunea managerului are ManagerApi; plata ramane o operatie distincta.
    private void changeState() {
        Long id = panel.selectedId();
        String state = panel.selectedState();
        if (managerApi == null || id == null || state == null) {
            return;
        }
        polling.stop();
        tasks.run("Stare incident", () -> managerApi.changeIncident(id, state), panel::showRows, this::resumePolling);
    }

    private void resumePolling() {
        if (tasks.isActive()) {
            polling.start();
        }
    }
}
