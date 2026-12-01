package ro.fuelflow.client.ui.panels;

import ro.fuelflow.client.api.dto.incidente.IncidentResponse;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Pattern;

// Panou de consultare; nu contine butoane de modificare a starii incidentelor.
public class IncidentePanel extends JPanel {

    private final JTextField search = UiStyle.field("", 20);
    private final JLabel status = UiStyle.muted("Raportează neplata din Vânzări, selectând alimentările.");
    private final DefaultTableModel model = UiStyle.model(
            "ID", "Tip", "Vânzare", "Produs", "Valoare", "Înmatriculare", "Data", "Stare", "Plată"
    );
    private final JTable table = UiStyle.table(model);

    // ClientApplication creeaza panoul, iar controllerul ii transmite lista statiei.
    public IncidentePanel() {
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel filter = new JPanel(new BorderLayout(12, 0));
        filter.setOpaque(false);
        filter.add(new JLabel("Caută înmatriculare, produs sau stare"), BorderLayout.WEST);
        filter.add(search, BorderLayout.CENTER);

        JPanel heading = new JPanel(new BorderLayout(0, 14));
        heading.setOpaque(false);
        heading.add(UiStyle.title("Incidente de neplată"), BorderLayout.NORTH);
        heading.add(filter, BorderLayout.SOUTH);

        add(heading, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        initSearch();
    }

    // Filtreaza local tabelul, fara cereri suplimentare la fiecare litera.
    private void initSearch() {
        search.getDocument().addDocumentListener(new DocumentListener() {
            // Swing cere refiltrarea dupa adaugare de text.
            @Override
            public void insertUpdate(DocumentEvent event) {
                filter();
            }

            // Swing cere refiltrarea dupa stergere de text.
            @Override
            public void removeUpdate(DocumentEvent event) {
                filter();
            }

            // Foloseste acelasi filtru pentru celelalte modificari.
            @Override
            public void changedUpdate(DocumentEvent event) {
                filter();
            }
        });
    }

    // Actualizeaza filtrul de afisare pastrand datele originale ale tabelului.
    private void filter() {
        TableRowSorter<?> sorter = (TableRowSorter<?>) table.getRowSorter();
        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(search.getText())));
    }

    // Primeste lista de la controller; plata ramane separata de starea schimbata ulterior de manager.
    public void showRows(IncidentResponse[] rows) {
        Object[][] data = new Object[rows.length][];

        for (int index = 0; index < rows.length; index++) {
            IncidentResponse incident = rows[index];
            data[index] = new Object[]{
                    incident.getId(),
                    "INCARCARE_EV".equals(incident.getTip()) ? "EV" : "Carburant",
                    incident.getIdVanzare(),
                    incident.getProdus(),
                    incident.getValoare(),
                    incident.getInmatriculare(),
                    incident.getDataOra(),
                    incident.getStare(),
                    incident.isAchitat() ? "Încasată" : "Neîncasată"
            };
        }

        if (!UiStyle.sameRows(model, data)) {
            UiStyle.clearSelection(table);
            UiStyle.fillRows(model, data);
        }

        showStatus(rows.length + " incidente • Starea se gestionează de manager/admin • Automat, la 5 secunde");
    }

    // Goleste datele la parasirea panoului.
    public void clearData() {
        UiStyle.clearSelection(table);
        model.setRowCount(0);
    }

    // Respecta contractul comun TaskRunner; nu exista operatii de blocat pe acest panou consultabil.
    public void setBusy(boolean value) {
        setCursor(Cursor.getPredefinedCursor(value ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    // Afiseaza starea citirii datelor.
    public void showStatus(String text) {
        status.setText(text);
        status.setToolTipText(text);
    }
}
