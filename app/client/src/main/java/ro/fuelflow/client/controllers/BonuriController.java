package ro.fuelflow.client.controllers;

import ro.fuelflow.client.api.CasierApi;
import ro.fuelflow.client.api.dto.bonuri.BonResponse;
import ro.fuelflow.client.polling.PollingManager;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.tasks.TaskRunner;
import ro.fuelflow.client.ui.dialogs.BonDialog;
import ro.fuelflow.client.ui.panels.BonuriPanel;

import javax.swing.JOptionPane;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

// Gestioneaza citirea si anularea bonurilor proprii; transmite marcajele catre panoul de vanzari.
public class BonuriController implements ScreenController {

    private final BonuriPanel panel;
    private final CasierApi api;
    private final TaskRunner tasks;
    private final PollingManager polling;
    private final Consumer<List<BonResponse.Linie>> onCancelled;

    // StatieController injecteaza componentele si legatura vizuala cu vanzarile revenite.
    public BonuriController(BonuriPanel panel, CasierApi api, SessionManager sessions,
                            Runnable expired, Consumer<List<BonResponse.Linie>> onCancelled) {

        this.panel = panel;
        this.api = api;
        this.onCancelled = onCancelled;
        tasks = new TaskRunner(sessions, panel::setBusy, panel::showStatus, expired);
        polling = new PollingManager(5000, this::refresh);
        panel.onLoad(this::refresh);
        panel.onDetails(this::details);
        panel.onCancel(this::cancel);
    }

    // Navigation activeaza polling-ul la intrarea in istoric.
    @Override
    public void start() {
        tasks.start();
        polling.start();
    }

    // Navigation opreste lucrul si goleste datele vizibile la iesire.
    @Override
    public void stop() {
        polling.stop();
        tasks.stop();
        panel.clearData();
    }

    // Returneaza panoului bonurile din ziua introdusa.
    private void refresh() {
        LocalDate day = panel.day();
        if (day != null) {
            tasks.load("Istoric bonuri", () -> api.receipts(day), panel::showRows);
        }
    }

    // Citeste liniile actuale ale bonului si deschide previzualizarea.
    private void details() {
        BonResponse selected = panel.selected();
        if (selected == null) {
            return;
        }

        polling.stop();
        tasks.run("Consultare bon", () -> api.receipt(selected.getId()),
                receipt -> BonDialog.show(panel, receipt), this::resumePolling);
    }

    // Cere confirmarea, anuleaza bonul si marcheaza temporar vanzarile desprinse.
    private void cancel() {
        BonResponse selected = panel.selected();
        if (selected == null || !"valid".equals(selected.getStare())) {
            return;
        }

        polling.stop();
        int answer = JOptionPane.showConfirmDialog(panel,
                "Anulezi bonul #" + selected.getNumar()
                        + "?\nAlimentările revin la încasare. Bonul rămâne în istoric.",
                "Anulare bon", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (answer != JOptionPane.YES_OPTION) {
            resumePolling();
            return;
        }

        tasks.run("Anulare bon", () -> api.cancel(selected.getId()), receipt -> {
            onCancelled.accept(receipt.getLinii());
            panel.showStatus("Bonul a fost anulat. Alimentările pot fi încasate din nou.");
        }, this::resumePolling);
    }

    // Reia citirea dupa inchiderea dialogului, daca istoricul este inca activ.
    private void resumePolling() {
        if (tasks.isActive()) {
            polling.start();
        }
    }
}
