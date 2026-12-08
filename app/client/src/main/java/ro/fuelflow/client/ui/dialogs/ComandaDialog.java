package ro.fuelflow.client.ui.dialogs;

import ro.fuelflow.client.api.dto.comenzi.ComandaOptions;
import ro.fuelflow.client.api.dto.comenzi.ComandaRequest;
import ro.fuelflow.client.api.dto.comenzi.ComandaResponse;
import ro.fuelflow.client.ui.style.UiStyle;
import ro.fuelflow.client.ui.style.UiStyle.Choice;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Pregateste o comanda cu furnizor si cantitati; preturile sunt introduse separat, la receptie.
public class ComandaDialog extends JDialog {

    private final JComboBox<Choice<Long>> supplier = new JComboBox<>();
    private final JComboBox<Choice<ComandaOptions.Optiune>> fuel = new JComboBox<>();
    private final JTextField quantity = UiStyle.field("", 12);
    private final DefaultTableModel model = UiStyle.model("Produs", "Cantitate, l");
    private final JTable table = UiStyle.table(model);
    private final List<ComandaRequest.Linie> lines = new ArrayList<>();
    private ComandaRequest result;

    // ComenziController furnizeaza optiunile si, la editare, comanda existenta.
    private ComandaDialog(Component parent, ComandaOptions options, ComandaResponse existing) {
        super(SwingUtilities.getWindowAncestor(parent), existing == null ? "Comandă nouă" : "Modifică comanda #" + existing.getId(),
                ModalityType.APPLICATION_MODAL);
        for (ComandaOptions.Optiune item : options.getFurnizori()) {
            supplier.addItem(new Choice<>(item.getId(), item.getNume()));
        }
        for (ComandaOptions.Optiune item : options.getCarburanti()) {
            fuel.addItem(new Choice<>(item, item.getNume()));
        }
        initComponents();
        if (existing != null) {
            supplier.setSelectedIndex(-1);
            for (int index = 0; index < supplier.getItemCount(); index++) {
                if (supplier.getItemAt(index).getValue().equals(existing.getFurnizorId())) {
                    supplier.setSelectedIndex(index);
                }
            }
            for (ComandaResponse.Linie item : existing.getLinii()) {
                lines.add(new ComandaRequest.Linie(item.getCarburantId(), item.getComandat()));
                model.addRow(new Object[]{item.getProdus(), item.getComandat()});
            }
        }
        UiStyle.place(this, parent, 720, 550);
    }

    // Returneaza DTO-ul complet catre controller sau null cand utilizatorul renunta.
    public static ComandaRequest show(Component parent, ComandaOptions options, ComandaResponse existing) {
        if (options.getFurnizori().isEmpty() || options.getCarburanti().isEmpty()) {
            UiStyle.warning(parent, "Sunt necesare un furnizor activ și un carburant din rezervoarele stației.");
            return null;
        }
        ComandaDialog dialog = new ComandaDialog(parent, options, existing);
        dialog.setVisible(true);
        return dialog.result;
    }

    // Construieste formularul si leaga doar actiunile locale de editare.
    private void initComponents() {
        JPanel fields = new JPanel(new GridLayout(0, 2, 12, 12));
        UiStyle.formRow(fields, "Furnizor", supplier);
        UiStyle.formRow(fields, "Carburant", fuel);
        UiStyle.formRow(fields, "Cantitate, litri", quantity);
        JButton add = UiStyle.button("Adaugă linia", false);
        JButton remove = UiStyle.button("Elimină linia", false);
        JButton close = UiStyle.button("Renunță", false);
        JButton save = UiStyle.button("Salvează comanda", true);
        add.addActionListener(event -> addLine());
        remove.addActionListener(event -> removeLine());
        close.addActionListener(event -> dispose());
        save.addActionListener(event -> confirm());

        JPanel lineActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lineActions.add(add);
        lineActions.add(remove);
        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.add(fields, BorderLayout.NORTH);
        top.add(lineActions, BorderLayout.SOUTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(close);
        actions.add(save);
        JPanel content = UiStyle.card(new BorderLayout(0, 16));
        content.add(top, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);
    }

    // Adauga o cantitate pozitiva pentru un carburant care nu exista deja in lista.
    private void addLine() {
        int index = fuel.getSelectedIndex();
        BigDecimal value = UiStyle.number(quantity.getText(), 3);
        if (index < 0 || value == null || value.signum() <= 0 || value.precision() > 12 || lines.size() >= 100) {
            UiStyle.warning(this, "Alege carburantul și o cantitate pozitivă, cu maximum trei zecimale.");
            return;
        }
        ComandaOptions.Optiune selected = fuel.getItemAt(index).getValue();
        if (lines.stream().anyMatch(item -> item.getCarburantId().equals(selected.getId()))) {
            UiStyle.warning(this, "Carburantul există deja. Elimină linia înainte să schimbi cantitatea.");
            return;
        }
        lines.add(new ComandaRequest.Linie(selected.getId(), value));
        model.addRow(new Object[]{selected.getNume(), value});
        quantity.setText("");
    }

    // Elimina linia selectata din formular, fara o scriere pe server.
    private void removeLine() {
        int selected = table.getSelectedRow();
        if (selected >= 0) {
            int row = table.convertRowIndexToModel(selected);
            UiStyle.clearSelection(table);
            lines.remove(row);
            model.removeRow(row);
        }
    }

    // Returneaza cererea catre controller; serviciul serverului revalideaza eligibilitatea.
    private void confirm() {
        int index = supplier.getSelectedIndex();
        if (index < 0 || lines.isEmpty()) {
            UiStyle.warning(this, "Alege furnizorul și adaugă cel puțin o linie.");
            return;
        }
        result = new ComandaRequest(supplier.getItemAt(index).getValue(), List.copyOf(lines));
        dispose();
    }
}
