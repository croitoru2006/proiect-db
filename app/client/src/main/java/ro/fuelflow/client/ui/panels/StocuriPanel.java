package ro.fuelflow.client.ui.panels;

import ro.fuelflow.client.api.dto.manager.StocResponse;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;

// Stocurile statiei si alertele sub prag; managerul consulta fara a edita rezervoare sau preturi.
public class StocuriPanel extends JPanel {

    private final JCheckBox alertsOnly = new JCheckBox("Doar sub nivelul minim");
    private final JLabel status = UiStyle.muted("Se încarcă stocurile...");
    private final DefaultTableModel model = UiStyle.model(
            "Rezervor", "Produs", "Capacitate, l", "Stoc, l", "Minim, l", "Spațiu, l", "Alertă");
    private final JTable table = UiStyle.table(model);

    // StatieController creeaza panoul si il transmite controllerului de citire.
    public StocuriPanel() {
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        alertsOnly.setOpaque(false);
        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(UiStyle.title("Stocuri și alerte"), BorderLayout.NORTH);
        top.add(alertsOnly, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        alertsOnly.addActionListener(event -> filter());
    }

    // Filtreaza local alertele, fara sa ceara alte date de pe server.
    private void filter() {
        TableRowSorter<?> sorter = (TableRowSorter<?>) table.getRowSorter();
        sorter.setRowFilter(alertsOnly.isSelected() ? RowFilter.regexFilter("true", 6) : null);
    }

    // Primeste stocurile si actualizeaza tabelul doar daca valorile s-au schimbat.
    public void showRows(StocResponse[] rows) {
        Object[][] data = new Object[rows.length][];
        int alerts = 0;
        for (int index = 0; index < rows.length; index++) {
            StocResponse item = rows[index];
            data[index] = new Object[]{item.getNumar(), item.getProdus(), item.getCapacitate(),
                    item.getStoc(), item.getMinim(), item.getLiber(), item.isAlerta()};
            if (item.isAlerta()) {
                alerts++;
            }
        }
        if (!UiStyle.sameRows(model, data)) {
            UiStyle.clearSelection(table);
            UiStyle.fillRows(model, data);
        }
        showStatus(rows.length + " rezervoare • " + alerts + " sub nivelul minim");
    }

    // Goleste datele atunci cand navigarea paraseste panoul.
    public void clearData() {
        UiStyle.clearSelection(table);
        model.setRowCount(0);
    }

    // Primeste mesajul controllerului sau sumarul stocurilor.
    public void showStatus(String text) {
        status.setText(text);
    }
}
