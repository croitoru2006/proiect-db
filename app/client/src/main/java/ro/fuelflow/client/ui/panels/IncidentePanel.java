package ro.fuelflow.client.ui.panels;

import ro.fuelflow.client.api.dto.incidente.IncidentResponse;
import ro.fuelflow.client.ui.style.UiStyle;
import ro.fuelflow.client.ui.style.UiStyle.Choice;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Pattern;

// Casierul consulta incidentele, iar managerul poate modifica manual starea administrativa.
public class IncidentePanel extends JPanel {

    private final JTextField search = UiStyle.field("", 20);
    private final JLabel status = UiStyle.muted("Raportează neplata din Vânzări, selectând alimentările.");
    private final DefaultTableModel model = UiStyle.model(
            "ID", "Tip", "Vânzare", "Produs", "Valoare", "Înmatriculare", "Data", "Stare", "Plată"
    );
    private final JTable table = UiStyle.table(model);
    private final boolean editable;
    private final JComboBox<Choice<String>> state = new JComboBox<>();
    private final JButton saveState = UiStyle.button("Salvează starea", true);
    private boolean busy;

    // StatieController creeaza panoul, iar controllerul ii transmite lista statiei.
    public IncidentePanel(boolean editable) {
        this.editable = editable;
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(2).setPreferredWidth(65);
        table.getColumnModel().getColumn(6).setMinWidth(165);
        table.getColumnModel().getColumn(7).setMinWidth(145);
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
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        if (editable) {
            state.addItem(new Choice<>("deschis", "Deschis"));
            state.addItem(new Choice<>("recuperat", "Recuperat"));
            state.addItem(new Choice<>("anuntata politia", "Anunțată poliția"));
            state.addItem(new Choice<>("inchis", "Închis"));
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            actions.setOpaque(false);
            actions.add(new JLabel("Stare incident"));
            actions.add(state);
            actions.add(saveState);
            actions.add(UiStyle.muted("Schimbarea stării nu înregistrează o plată."));
            content.add(actions, BorderLayout.SOUTH);
        }
        add(content, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        table.getSelectionModel().addListSelectionListener(event -> showSelection());
        state.addActionListener(event -> updateButtons());
        initSearch();
        updateButtons();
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

        showStatus(rows.length + " incidente");
    }

    // Goleste datele la parasirea panoului.
    public void clearData() {
        UiStyle.clearSelection(table);
        model.setRowCount(0);
    }

    // Blocheaza actiunea managerului pe durata unei cereri; casierul ramane doar cu citirea.
    public void setBusy(boolean value) {
        busy = value;
        updateButtons();
    }

    // Returneaza ID-ul selectat catre controller, inclusiv dupa filtrare sau sortare.
    public Long selectedId() {
        int selected = table.getSelectedRow();
        return selected < 0 ? null : ((Number) model.getValueAt(table.convertRowIndexToModel(selected), 0)).longValue();
    }

    // Returneaza codul SQL al starii alese de manager.
    public String selectedState() {
        int selected = state.getSelectedIndex();
        return selected < 0 ? null : state.getItemAt(selected).getValue();
    }

    // Afiseaza starea randului curent in lista managerului.
    private void showSelection() {
        int selected = table.getSelectedRow();
        if (editable && selected >= 0) {
            Object current = model.getValueAt(table.convertRowIndexToModel(selected), 7);
            for (int index = 0; index < state.getItemCount(); index++) {
                if (state.getItemAt(index).getValue().equals(current)) {
                    state.setSelectedIndex(index);
                    break;
                }
            }
        }
        updateButtons();
    }

    // Activeaza salvarea doar pentru manager, cu selectie si o stare schimbata.
    private void updateButtons() {
        int selected = table.getSelectedRow();
        boolean changed = selected >= 0 && !java.util.Objects.equals(selectedState(),
                model.getValueAt(table.convertRowIndexToModel(selected), 7));
        state.setEnabled(editable && !busy && selected >= 0);
        saveState.setEnabled(editable && !busy && changed);
    }

    // Controllerul managerului leaga salvarea; casierul nu afiseaza aceasta actiune.
    public void onChangeState(Runnable callback) {
        saveState.addActionListener(event -> callback.run());
    }

    // Afiseaza starea citirii datelor.
    public void showStatus(String text) {
        status.setText(text);
        status.setToolTipText(text);
    }
}
