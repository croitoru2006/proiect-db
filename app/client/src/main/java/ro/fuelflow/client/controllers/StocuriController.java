package ro.fuelflow.client.controllers;

import ro.fuelflow.client.api.ManagerApi;
import ro.fuelflow.client.polling.PollingManager;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.tasks.TaskRunner;
import ro.fuelflow.client.ui.panels.StocuriPanel;

// Actualizeaza stocurile statiei si alertele; nu are operatii de modificare a rezervoarelor.
public class StocuriController implements ScreenController {

    private final StocuriPanel panel;
    private final ManagerApi api;
    private final TaskRunner tasks;
    private final PollingManager polling;

    // StatieController injecteaza componentele, iar controllerul creeaza propriul timer.
    public StocuriController(StocuriPanel panel, ManagerApi api, SessionManager sessions, Runnable expired) {
        this.panel = panel;
        this.api = api;
        tasks = new TaskRunner(sessions, panel::showStatus, expired);
        polling = new PollingManager(5000, this::refresh);
    }

    // Porneste polling-ul cand Navigation afiseaza stocurile.
    @Override
    public void start() {
        tasks.start();
        polling.start();
    }

    // Opreste polling-ul si elimina datele sesiunii la iesirea din panou.
    @Override
    public void stop() {
        polling.stop();
        tasks.stop();
        panel.clearData();
    }

    private void refresh() {
        tasks.load("Stocuri statie", api::stocks, panel::showRows);
    }
}
