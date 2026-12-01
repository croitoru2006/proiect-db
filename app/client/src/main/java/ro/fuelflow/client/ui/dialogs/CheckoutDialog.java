package ro.fuelflow.client.ui.dialogs;

import ro.fuelflow.client.api.dto.bonuri.BonRequest;
import ro.fuelflow.client.api.dto.vanzari.VanzareResponse;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Colecteaza impartirea platii; numerarul se completeaza automat din total minus card.
public class CheckoutDialog extends JDialog {

    private final List<VanzareResponse> sales;
    private final BigDecimal total;
    private final JTextField card = UiStyle.field("0.00", 14);
    private final JTextField cash = UiStyle.field("", 14);
    private final JLabel message = UiStyle.muted("Numerarul se calculează automat.");
    private final JButton pay = UiStyle.button("Încasează și emite bon", true);
    private BonRequest result;

    // Controllerul deschide dialogul cu o copie a selectiei, fara a tine polling-ul pornit.
    private CheckoutDialog(Component parent, List<VanzareResponse> selected) {
        super(SwingUtilities.getWindowAncestor(parent), "Încasare și emitere bon", ModalityType.APPLICATION_MODAL);
        sales = List.copyOf(selected);
        BigDecimal value = BigDecimal.ZERO;
        for (VanzareResponse sale : sales) {
            value = value.add(sale.getValoare());
        }
        total = value;

        initComponents();
        initListeners();
        calculateCash();
        UiStyle.place(this, parent, 620, 480);
    }

    // Returneaza selectia si plata catre VanzariController sau null daca utilizatorul renunta.
    public static BonRequest show(Component parent, List<VanzareResponse> selected) {
        CheckoutDialog dialog = new CheckoutDialog(parent, selected);
        dialog.setVisible(true);
        return dialog.result;
    }

    // Construieste sumarul vanzarilor, campurile de plata si actiunile dialogului.
    private void initComponents() {
        JPanel content = UiStyle.card(new BorderLayout(0, 16));
        content.add(UiStyle.title("Total " + UiStyle.money(total)), BorderLayout.NORTH);

        JTextArea summary = new JTextArea();
        summary.setEditable(false);
        summary.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        for (VanzareResponse sale : sales) {
            String equipment = "INCARCARE_EV".equals(sale.getTip()) ? "Stație EV " : "Pompă ";
            summary.append(equipment + sale.getNumarEchipament() + " / " + sale.getNumarDuza()
                    + " • " + sale.getProdus() + " • " + UiStyle.money(sale.getValoare()) + "\n");
        }

        cash.setEditable(false);
        cash.setBackground(UiStyle.BACKGROUND);

        JPanel form = new JPanel(new GridLayout(0, 2, 12, 12));
        form.setOpaque(false);
        UiStyle.formRow(form, "Plată cu cardul", card);
        UiStyle.formRow(form, "Numerar calculat", cash);

        JButton cashOnly = UiStyle.button("Numerar", false);
        JButton cardOnly = UiStyle.button("Card", false);
        JButton mixed = UiStyle.button("Mixt", false);
        cashOnly.addActionListener(event -> card.setText("0.00"));
        cardOnly.addActionListener(event -> card.setText(total.toPlainString()));
        mixed.addActionListener(event -> {
            card.requestFocusInWindow();
            card.selectAll();
        });

        JPanel modes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        modes.setOpaque(false);
        modes.add(cashOnly);
        modes.add(cardOnly);
        modes.add(mixed);

        JPanel payment = new JPanel(new BorderLayout(0, 12));
        payment.setOpaque(false);
        payment.add(modes, BorderLayout.NORTH);
        payment.add(form, BorderLayout.CENTER);
        payment.add(message, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(new JScrollPane(summary), BorderLayout.CENTER);
        center.add(payment, BorderLayout.SOUTH);

        JButton cancel = UiStyle.button("Renunță", false);
        cancel.addActionListener(event -> dispose());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(cancel);
        actions.add(pay);

        content.add(center, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);
    }

    // Leaga recalcularea numerarului si confirmarea fara reguli duplicate de HTTP.
    private void initListeners() {
        card.getDocument().addDocumentListener(new DocumentListener() {
            // Recalculeaza numerarul dupa adaugare de text.
            @Override
            public void insertUpdate(DocumentEvent event) {
                calculateCash();
            }

            // Recalculeaza numerarul dupa stergere de text.
            @Override
            public void removeUpdate(DocumentEvent event) {
                calculateCash();
            }

            // Pastreaza aceeasi reactie la celelalte modificari.
            @Override
            public void changedUpdate(DocumentEvent event) {
                calculateCash();
            }
        });
        pay.addActionListener(event -> confirmPayment());
    }

    // Completeaza diferenta in numerar; blocheaza sume negative, invalide sau mai mari decat totalul.
    private void calculateCash() {
        BigDecimal amount = UiStyle.number(card.getText(), 2);
        boolean valid = amount != null && amount.compareTo(total) <= 0;
        pay.setEnabled(valid);

        if (!valid) {
            cash.setText("--");
            message.setForeground(UiStyle.RED);
            message.setText("Cardul trebuie să fie între 0 și " + UiStyle.money(total) + ".");
            return;
        }

        cash.setText(total.subtract(amount).toPlainString());
        message.setForeground(UiStyle.MUTED);
        message.setText("Numerarul se calculează automat. Card + numerar = total.");
    }

    // Construieste DTO-ul primit de controller; serverul reverifica totalul din baza de date.
    private void confirmPayment() {
        BigDecimal cardAmount = UiStyle.number(card.getText(), 2);
        if (cardAmount == null || cardAmount.compareTo(total) > 0) {
            return;
        }

        List<BonRequest.VanzareId> selected = new ArrayList<>();
        for (VanzareResponse sale : sales) {
            selected.add(new BonRequest.VanzareId(sale.getTip(), sale.getIdVanzare()));
        }

        result = new BonRequest(selected, total.subtract(cardAmount), cardAmount);
        dispose();
    }
}
