package ro.fuelflow.client.controllers;

import ro.fuelflow.client.api.ManagerApi;
import ro.fuelflow.client.polling.PollingManager;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.tasks.TaskRunner;
import ro.fuelflow.client.ui.panels.ManagerDashboardPanel;

import java.time.LocalDate;

// Citeste sumarul statiei in fundal numai cat timp dashboardul managerului este vizibil.
public class DashboardController implements ScreenController {

    private final ManagerDashboardPanel panel;
    private final ManagerApi api;
    private final TaskRunner tasks;
    private final PollingManager polling;

    // StatieController injecteaza panoul si API-ul; TaskRunner previne suprapunerea cererilor.
    public DashboardController(ManagerDashboardPanel panel, ManagerApi api, SessionManager sessions, Runnable expired) {
        this.panel = panel;
        this.api = api;
        tasks = new TaskRunner(sessions, panel::showStatus, expired);
        polling = new PollingManager(10000, this::refresh);
        panel.onLoad(this::refresh);
    }

    // Navigation porneste citirea imediata si apoi actualizarea la zece secunde.
    @Override
    public void start() {
        tasks.start();
        polling.start();
    }

    // Navigation opreste timerul si invalideaza rezultatele intarziate.
    @Override
    public void stop() {
        polling.stop();
        tasks.stop();
        panel.clearData();
    }

    private void refresh() {
        LocalDate day = panel.day();
        if (day == null) {
            return;
        }
        tasks.load("Dashboard statie", () -> api.dashboard(day), panel::showData);
    }
}
