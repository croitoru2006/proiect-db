package ro.fuelflow.client.controllers;

import ro.fuelflow.client.api.CasierApi;
import ro.fuelflow.client.api.dto.bonuri.BonRequest;
import ro.fuelflow.client.api.dto.vanzari.VanzareResponse;
import ro.fuelflow.client.polling.PollingManager;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.tasks.TaskRunner;
import ro.fuelflow.client.ui.dialogs.BonDialog;
import ro.fuelflow.client.ui.dialogs.CheckoutDialog;
import ro.fuelflow.client.ui.dialogs.IncidentDialog;
import ro.fuelflow.client.ui.panels.VanzariPanel;

import java.util.ArrayList;
import java.util.List;

// Leaga selectia casierului de incasare sau raportare; HTTP-ul ruleaza numai prin TaskRunner.
public class VanzariController implements ScreenController {

    private final VanzariPanel panel;
    private final CasierApi api;
    private final TaskRunner tasks;
    private final PollingManager polling;

    // StatieController injecteaza manual componentele sesiunii si actiunea de reautentificare.
    public VanzariController(VanzariPanel panel, CasierApi api,
                             SessionManager sessions, Runnable expired) {

        this.panel = panel;
        this.api = api;
        tasks = new TaskRunner(sessions, panel::setBusy, panel::showStatus, expired);
        polling = new PollingManager(3000, this::refresh);
        panel.onPay(this::checkout);
        panel.onReport(this::report);
    }

    // Navigation porneste citirea imediata cand afiseaza vanzarile.
    @Override
    public void start() {
        tasks.start();
        polling.start();
    }

    // Navigation opreste timerul si ignora rezultatele intarziate la parasirea panoului.
    @Override
    public void stop() {
        polling.stop();
        tasks.stop();
        panel.clearData();
    }

    // Returneaza rezultatul GET direct panoului; nu suprapune doua citiri.
    private void refresh() {
        tasks.load("Lista vanzari", api::sales, panel::showRows);
    }

    // Colecteaza plata, trimite un singur POST si afiseaza bonul confirmat de server.
    private void checkout() {
        List<VanzareResponse> selected = panel.selected();
        if (selected.isEmpty()) {
            return;
        }

        polling.stop();
        BonRequest request = CheckoutDialog.show(panel, selected);

        if (request == null) {
            resumePolling();
            return;
        }

        tasks.run("Incasare", () -> api.issue(request),
                receipt -> BonDialog.show(panel, receipt), this::resumePolling);
    }

    // Colecteaza inmatricularea si descrierea, fara posibilitate de schimbare a starii.
    private void report() {
        List<VanzareResponse> selected = panel.selected();
        if (selected.isEmpty()) {
            return;
        }

        List<BonRequest.VanzareId> ids = new ArrayList<>();
        for (VanzareResponse sale : selected) {
            ids.add(new BonRequest.VanzareId(sale.getTip(), sale.getIdVanzare()));
        }

        polling.stop();
        var request = IncidentDialog.show(panel, ids);

        if (request == null) {
            resumePolling();
            return;
        }

        tasks.run("Raportare incident", () -> api.report(request),
                rows -> panel.showStatus("Incidentul a fost înregistrat."), this::resumePolling);
    }

    // Reia actualizarea numai daca utilizatorul se afla inca in acest panou.
    private void resumePolling() {
        if (tasks.isActive()) {
            polling.start();
        }
    }
}
