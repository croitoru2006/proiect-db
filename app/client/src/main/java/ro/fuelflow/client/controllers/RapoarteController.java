package ro.fuelflow.client.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ro.fuelflow.client.api.AdminApi;
import ro.fuelflow.client.session.SessionManager;
import ro.fuelflow.client.tasks.TaskRunner;
import ro.fuelflow.client.ui.panels.RapoartePanel;

import javax.swing.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

// Genereaza rapoarte numai la cerere si exporta tabelul curent; nu modifica date financiare.
public class RapoarteController implements ScreenController {

    private static final Logger logger = LoggerFactory.getLogger(RapoarteController.class);
    private final RapoartePanel panel;
    private final AdminApi api;
    private final TaskRunner tasks;

    // StatieController injecteaza panoul, API-ul administrativ si sesiunea.
    public RapoarteController(RapoartePanel panel, AdminApi api, SessionManager sessions, Runnable expired) {
        this.panel = panel;
        this.api = api;
        tasks = new TaskRunner(sessions, panel::setBusy, panel::showStatus, expired);
        panel.onGenerate(this::generate);
        panel.onExport(this::export);
    }

    // Activeaza actiunile la afisare; raportul nu se genereaza automat.
    @Override
    public void start() {
        tasks.start();
    }

    // Invalideaza rezultatele intarziate si elimina datele la iesire.
    @Override
    public void stop() {
        tasks.stop();
        panel.clearData();
    }

    // Valideaza ordinea datelor si trimite intervalul inclusiv catre server.
    private void generate() {
        var from = panel.from();
        var to = panel.to();
        if (from == null || to == null || from.isAfter(to)) {
            panel.showStatus("Verifică intervalul ales.");
            return;
        }
        tasks.run("Generare raport", () -> api.report(from, to), panel::showReport, () -> {
        });
    }

    // Salveaza CSV-ul tabelului consultat, cu diacritice si protectie pentru celule interpretate ca formule.
    private void export() {
        var data = panel.selectedTable();
        if (data == null) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("raport.csv"));
        if (chooser.showSaveDialog(panel) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        if (chooser.getSelectedFile().exists() && JOptionPane.showConfirmDialog(panel, "Înlocuiești fișierul existent?", "Export CSV", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        StringBuilder text = new StringBuilder("\uFEFF");
        row(text, data.getColoane());
        for (String[] cells : data.getRanduri()) {
            row(text, cells);
        }
        try {
            Files.writeString(chooser.getSelectedFile().toPath(), text, StandardCharsets.UTF_8);
            panel.showStatus("Raport exportat.");
        } catch (IOException exception) {
            logger.error("Export raport nereusit", exception);
            panel.showStatus("Exportul nu a reușit. Verifică logurile.");
        }
    }

    // Escaparea standard pastreaza delimitatorii si randurile noi din valori.
    private void row(StringBuilder output, String[] cells) {
        for (int index = 0; index < cells.length; index++) {
            if (index > 0) {
                output.append(';');
            }
            String text = cells[index] == null ? "" : cells[index];
            if (text.matches("^[=+@-].*")) {
                text = "'" + text;
            }
            output.append('"').append(text.replace("\"", "\"\"")).append('"');
        }
        output.append('\n');
    }
}
