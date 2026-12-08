package ro.fuelflow.client.ui.panels;

import ro.fuelflow.client.api.dto.admin.RaportResponse.Sectiune;
import ro.fuelflow.client.ui.components.TabelPanel;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

// Tarife, sugestii si istoricul preturilor; perioadele existente sunt numai pentru consultare.
public class PreturiPanel extends JPanel {

    private final JTabbedPane tabs = new JTabbedPane();
    private final JButton fuel = UiStyle.button("Preț carburant", true), electric = UiStyle.button("Preț EV", false);
    private final JLabel status = UiStyle.muted(" ");
    private boolean ready, busy;

    // StatieController creeaza acest panou doar pentru o statie selectata de administrator.
    public PreturiPanel() {
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(fuel);
        actions.add(electric);
        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(UiStyle.title("Prețuri"), BorderLayout.NORTH);
        top.add(actions, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        updateButtons();
    }

    // Actualizeaza numai tabelele cu continut schimbat, pastrand tabul ales.
    public void showData(Sectiune[] sections) {
        if (tabs.getTabCount() != sections.length) {
            tabs.removeAll();
            for (var section : sections) {
                tabs.addTab(section.getTitlu(), new TabelPanel());
            }
        }
        for (int index = 0; index < sections.length; index++) {
            ((TabelPanel) tabs.getComponentAt(index)).showData(sections[index].getTabel());
        }
        ready = true;
        updateButtons();
        showStatus(" ");
    }

    // Sugestia selectata poate precompleta noul pret, fara confirmare automata.
    public Map<String, String> selected() {
        return tabs.getSelectedComponent() instanceof TabelPanel table ? table.selected() : Map.of();
    }

    // Blocheaza confirmarea cat timp exista o cerere explicita in curs.
    public void setBusy(boolean value) {
        busy = value;
        updateButtons();
    }

    // Butoanele devin disponibile dupa citirea datelor statiei.
    private void updateButtons() {
        fuel.setEnabled(ready && !busy);
        electric.setEnabled(ready && !busy);
    }

    // Elimina preturile la parasirea statiei ori a sesiunii.
    public void clearData() {
        tabs.removeAll();
        ready = false;
        updateButtons();
    }

    // Afiseaza motivul refuzului sau problema de comunicare.
    public void showStatus(String text) {
        status.setText(text);
    }

    // Controllerul leaga formularul pentru carburant.
    public void onFuel(Runnable callback) {
        fuel.addActionListener(event -> callback.run());
    }

    // Controllerul leaga formularul pentru energia electrica.
    public void onElectric(Runnable callback) {
        electric.addActionListener(event -> callback.run());
    }
}
