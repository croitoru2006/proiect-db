package ro.fuelflow.client.ui.panels;

import ro.fuelflow.client.api.dto.comenzi.ComandaResponse;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

// Comenzile statiei, progresul receptiilor si liniile comenzii selectate; fara acces HTTP in panou.
public class ComenziPanel extends JPanel {

    private final JComboBox<String> filter = new JComboBox<>(new String[]{"În așteptare", "Livrate", "Anulate", "Toate"});
    private final JButton create = UiStyle.button("Comandă nouă", true);
    private final JButton edit = UiStyle.button("Modifică", false);
    private final JButton cancel = UiStyle.button("Anulează", false);
    private final JLabel source = UiStyle.muted("Selectează o comandă pentru a vedea liniile.");
    private final JLabel status = UiStyle.muted("Se încarcă comenzile...");
    private final DefaultTableModel model = UiStyle.model(
            "Comandă", "Furnizor", "Data", "Comandat, l", "Livrat, l", "Rămas, l", "Stare");
    private final JTable table = UiStyle.table(model);
    private final DefaultTableModel lines = UiStyle.model("Produs", "Comandat, l", "Livrat, l", "Rămas, l");
    private final JTable lineTable = UiStyle.table(lines);
    private List<ComandaResponse> all = List.of();
    private List<ComandaResponse> visible = List.of();
    private boolean busy;
    private boolean ready;

    // StatieController creeaza panoul, apoi controllerul leaga actiunile butoanelor.
    public ComenziPanel() {
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(filter);
        actions.add(create);
        actions.add(edit);
        actions.add(cancel);
        JPanel heading = new JPanel(new BorderLayout(0, 14));
        heading.setOpaque(false);
        heading.add(UiStyle.title("Comenzi de carburant"), BorderLayout.NORTH);
        heading.add(actions, BorderLayout.SOUTH);

        JPanel detail = new JPanel(new BorderLayout(0, 10));
        detail.setOpaque(false);
        detail.add(source, BorderLayout.NORTH);
        detail.add(new JScrollPane(lineTable), BorderLayout.CENTER);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), detail);
        split.setResizeWeight(0.65);
        split.setBorder(null);
        add(heading, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        filter.addActionListener(event -> render());
        table.getSelectionModel().addListSelectionListener(event -> showSelection());
        updateButtons();
    }

    // Returneaza comanda selectata chiar daca utilizatorul a sortat tabelul.
    public ComandaResponse selected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : visible.get(table.convertRowIndexToModel(row));
    }

    // Primeste istoricul complet; filtrarea dupa stare ramane locala.
    public void showRows(ComandaResponse[] rows) {
        all = List.of(rows);
        render();
        showStatus(all.size() + " comenzi • Modificarea și anularea sunt permise numai înaintea primei recepții.");
    }

    // Pastreaza selectia si evita refacerea tabelului cand polling-ul aduce aceleasi valori.
    private void render() {
        Long selectedId = selected() == null ? null : selected().getId();
        String[] states = {"plasata", "livrata", "anulata"};
        int selectedFilter = filter.getSelectedIndex();
        List<ComandaResponse> next = all.stream().filter(item -> selectedFilter == 3
                || states[selectedFilter].equals(item.getStare())).toList();
        Object[][] data = next.stream().map(item -> new Object[]{item.getId(), item.getFurnizor(), item.getData(),
                item.getComandat(), item.getLivrat(), item.getRamas(), item.getStare()}).toArray(Object[][]::new);
        if (!UiStyle.sameRows(model, data)) {
            UiStyle.clearSelection(table);
            visible = next;
            UiStyle.fillRows(model, data);
            for (int index = 0; index < visible.size(); index++) {
                if (visible.get(index).getId().equals(selectedId)) {
                    int row = table.convertRowIndexToView(index);
                    table.setRowSelectionInterval(row, row);
                    break;
                }
            }
        } else {
            visible = next;
        }
        showSelection();
    }

    // Afiseaza liniile si autorul fara o cerere HTTP suplimentara.
    private void showSelection() {
        ComandaResponse selected = selected();
        Object[][] data = selected == null ? new Object[0][] : selected.getLinii().stream().map(item -> new Object[]{
                item.getProdus(), item.getComandat(), item.getLivrat(), item.getRamas()
        }).toArray(Object[][]::new);
        if (!UiStyle.sameRows(lines, data)) {
            UiStyle.clearSelection(lineTable);
            UiStyle.fillRows(lines, data);
        }
        source.setText(selected == null ? "Selectează o comandă pentru a vedea liniile."
                : "Comanda #" + selected.getId() + " • Plasată de " + selected.getAngajat());
        updateButtons();
    }

    // Blocheaza editarea si anularea dupa prima receptie, pe baza eligibilitatii primite de la server.
    private void updateButtons() {
        ComandaResponse selected = selected();
        create.setEnabled(!busy && ready);
        edit.setEnabled(!busy && ready && selected != null && selected.isModificabila());
        cancel.setEnabled(!busy && selected != null && selected.isModificabila());
    }

    // Controllerul anunta ca furnizorii si carburantii au fost cititi cu succes.
    public void setReady(boolean value) {
        ready = value;
        updateButtons();
    }

    // TaskRunner dezactiveaza scrierile cat timp exista o cerere in curs.
    public void setBusy(boolean value) {
        busy = value;
        updateButtons();
    }

    // Navigation elimina datele sesiunii si selectiile de la iesirea din panou.
    public void clearData() {
        UiStyle.clearSelection(table);
        UiStyle.clearSelection(lineTable);
        all = List.of();
        visible = List.of();
        model.setRowCount(0);
        lines.setRowCount(0);
        setReady(false);
    }

    // Afiseaza sumarul sau problema returnata controllerului.
    public void showStatus(String text) {
        status.setText(text);
    }

    // Controllerul leaga formularul unei comenzi noi.
    public void onCreate(Runnable callback) {
        create.addActionListener(event -> callback.run());
    }

    // Controllerul leaga formularul comenzii selectate.
    public void onEdit(Runnable callback) {
        edit.addActionListener(event -> callback.run());
    }

    // Controllerul leaga confirmarea de anulare a comenzii selectate.
    public void onCancel(Runnable callback) {
        cancel.addActionListener(event -> callback.run());
    }
}
