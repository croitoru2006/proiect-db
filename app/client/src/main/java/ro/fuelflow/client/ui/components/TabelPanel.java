package ro.fuelflow.client.ui.components;

import ro.fuelflow.client.api.dto.admin.TabelResponse;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

// Afiseaza un rezultat SQL consultabil; nu cunoaste rute, tabele din baza sau reguli de scriere.
public class TabelPanel extends JPanel {

    private final DefaultTableModel model = UiStyle.model();
    private final JTable table = UiStyle.table(model);
    private String[] keys = new String[0];
    private TabelResponse data;

    // Panourile de administrare si rapoarte creeaza acelasi tabel cu sortare numerica si date reale.
    public TabelPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    // Pastreaza selectia si modelul nemodificat cand polling-ul aduce aceleasi date.
    public void showData(TabelResponse updated) {
        Map<String, String> selected = selected();
        String id = selected.get("id");
        Object[][] rows = new Object[updated.getRanduri().length][];
        for (int row = 0; row < rows.length; row++) {
            rows[row] = new Object[updated.getChei().length];
            for (int col = 0; col < rows[row].length; col++) {
                rows[row][col] = value(updated.getRanduri()[row][col], updated.getTipuri()[col]);
            }
        }
        boolean columnsChanged = !Arrays.equals(keys, updated.getChei());
        if (columnsChanged || !UiStyle.sameRows(model, rows)) {
            UiStyle.clearSelection(table);
            if (columnsChanged) {
                keys = updated.getChei();
                model.setColumnIdentifiers(updated.getColoane());
            }
            UiStyle.fillRows(model, rows);
            if (columnsChanged) {
                configureColumns(updated);
            }
            int idCol = Arrays.asList(keys).indexOf("id");
            if (id != null && idCol >= 0) {
                for (int row = 0; row < rows.length; row++) {
                    if (id.equals(updated.getRanduri()[row][idCol])) {
                        int view = table.convertRowIndexToView(row);
                        if (view >= 0) {
                            table.setRowSelectionInterval(view, view);
                        }
                        break;
                    }
                }
            }
        }
        data = updated;
    }

    // Ascunde numai ID-urile de referinta folosite la editare; denumirile raman vizibile.
    private void configureColumns(TabelResponse source) {
        for (int modelCol = 0; modelCol < keys.length; modelCol++) {
            int view = table.convertColumnIndexToView(modelCol);
            if (view < 0) {
                continue;
            }
            var column = table.getColumnModel().getColumn(view);
            if (keys[modelCol].endsWith("Id")) {
                table.removeColumn(column);
                continue;
            }
            column.setPreferredWidth("DATA_ORA".equals(source.getTipuri()[modelCol]) ? 180 :
                    "id".equals(keys[modelCol]) ? 65 : 140);
        }
    }

    // Reface tipurile din textul exact trimis de server, fara pierdere de precizie la bani.
    private Object value(String text, String type) {
        if (text == null) {
            return null;
        }
        return switch (type) {
            case "DECIMAL" -> new BigDecimal(text);
            case "NUMAR" -> Long.valueOf(text);
            case "BOOLEAN" -> Boolean.valueOf(text);
            case "DATA" -> LocalDate.parse(text);
            case "DATA_ORA" -> LocalDateTime.parse(text.replace(' ', 'T'));
            default -> text;
        };
    }

    // Returneaza valorile randului selectat pentru formular, independent de sortare si coloane ascunse.
    public Map<String, String> selected() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            return Map.of();
        }
        int row = table.convertRowIndexToModel(selected);
        Map<String, String> result = new LinkedHashMap<>();
        for (int col = 0; col < keys.length; col++) {
            Object value = model.getValueAt(row, col);
            result.put(keys[col], value == null ? null : value.toString());
        }
        return result;
    }

    // Filtreaza local toate coloanele, fara o cerere HTTP la fiecare cautare.
    public void filter(String text) {
        ((TableRowSorter<?>) table.getRowSorter()).setRowFilter(text.isBlank() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
    }

    // Controllerul poate actualiza butoanele dupa schimbarea selectiei.
    public void onSelect(Runnable callback) {
        table.getSelectionModel().addListSelectionListener(event -> callback.run());
    }

    // Returneaza rezultatul pentru exportul raportului curent, fara o noua interogare.
    public TabelResponse data() {
        return data;
    }

    // Elimina datele la inchiderea sesiunii sau schimbarea categoriei.
    public void clearData() {
        UiStyle.clearSelection(table);
        model.setRowCount(0);
        data = null;
    }
}
