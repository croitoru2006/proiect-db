package ro.fuelflow.client.ui.dialogs;

import ro.fuelflow.client.api.dto.bonuri.BonRequest.VanzareId;
import ro.fuelflow.client.api.dto.incidente.IncidentRequest;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import java.awt.*;
import java.util.List;

// Formular de raportare pentru casier; starea nu este un camp editabil.
public class IncidentDialog extends JDialog {

    private final List<VanzareId> sales;
    private final JTextField plate = UiStyle.field("", 20);
    private final JTextArea description = new JTextArea(5, 30);
    private IncidentRequest result;

    // VanzariController creeaza formularul cu vanzarile selectate.
    private IncidentDialog(Component parent, List<VanzareId> sales) {
        super(SwingUtilities.getWindowAncestor(parent), "Raportează neplată", ModalityType.APPLICATION_MODAL);
        this.sales = List.copyOf(sales);

        JPanel content = UiStyle.card(new BorderLayout(0, 16));
        JPanel form = new JPanel(new GridLayout(0, 2, 12, 12));
        form.setOpaque(false);
        UiStyle.formRow(form, "Înmatriculare", plate);
        UiStyle.formRow(form, "Vânzări selectate", new JLabel(String.valueOf(sales.size())));

        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.add(new JLabel("Descriere, maximum 500 caractere"), BorderLayout.NORTH);
        center.add(new JScrollPane(description), BorderLayout.CENTER);

        JButton cancel = UiStyle.button("Renunță", false);
        JButton save = UiStyle.button("Raportează incidentul", true);
        cancel.addActionListener(event -> dispose());
        save.addActionListener(event -> confirm());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(cancel);
        actions.add(save);

        content.add(form, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);
        UiStyle.place(this, parent, 600, 390);
    }

    // Returneaza raportarea catre controller sau null daca utilizatorul inchide formularul.
    public static IncidentRequest show(Component parent, List<VanzareId> sales) {
        IncidentDialog dialog = new IncidentDialog(parent, sales);
        dialog.setVisible(true);
        return dialog.result;
    }

    // Verifica datele de forma si returneaza un DTO fara camp de schimbare a starii.
    private void confirm() {
        String number = plate.getText().strip();
        String text = description.getText().strip();

        if (number.isEmpty() || number.length() > 20 || text.length() > 500) {
            UiStyle.warning(this, "Înmatricularea este obligatorie (max. 20), iar descrierea are max. 500 caractere.");
            return;
        }

        result = new IncidentRequest(sales, number, text);
        dispose();
    }
}
