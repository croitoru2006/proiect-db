package ro.fuelflow.client.ui.dialogs;

import ro.fuelflow.client.api.dto.livrari.LivrareRequest;
import ro.fuelflow.client.api.dto.livrari.ReceptieOptions;
import ro.fuelflow.client.ui.components.DateField;
import ro.fuelflow.client.ui.style.UiStyle;
import ro.fuelflow.client.ui.style.UiStyle.Choice;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Pregateste descarcarile unei comenzi existente; serverul confirma disponibilitatea la salvare.
public class ReceptieDialog extends JDialog {

    private final ReceptieOptions options;
    private final List<LivrareRequest.Linie> lines = new ArrayList<>();

    private final JComboBox<Choice<Long>> order = new JComboBox<>();
    private final JComboBox<Choice<ReceptieOptions.ComandaLinie>> line = new JComboBox<>();
    private final JComboBox<Choice<ReceptieOptions.Rezervor>> tank = new JComboBox<>();
    private final DateField date = new DateField();
    private final JTextField aviz = UiStyle.field("", 12);
    private final JTextField factura = UiStyle.field("", 12);
    private final JTextField quantity = UiStyle.field("", 12);
    private final JTextField price = UiStyle.field("", 12);

    private final DefaultTableModel model = UiStyle.model("Produs", "Rezervor", "Litri", "Preț achiziție", "Valoare");
    private final JTable table = UiStyle.table(model);
    private final JButton add = UiStyle.button("Adaugă descărcarea", false);
    private final JButton remove = UiStyle.button("Elimină linia", false);
    private final JButton cancel = UiStyle.button("Renunță", false);
    private final JButton save = UiStyle.button("Înregistrează recepția", true);
    private LivrareRequest result;

    // LivrariController creeaza dialogul cu optiunile citite in fundal.
    private ReceptieDialog(Component parent, ReceptieOptions options) {
        super(SwingUtilities.getWindowAncestor(parent), "Recepție carburant", ModalityType.APPLICATION_MODAL);
        this.options = options;
        initComponents();
        initListeners();
        loadOrders();
        UiStyle.place(this, parent, 850, 740);
    }

    // Returneaza cererea catre controller sau null cand nu sunt comenzi ori utilizatorul renunta.
    public static LivrareRequest show(Component parent, ReceptieOptions options) {
        if (options.getComenzi().isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Nu sunt comenzi cu cantități rămase de primit.");
            return null;
        }

        ReceptieDialog dialog = new ReceptieDialog(parent, options);
        dialog.setVisible(true);
        return dialog.result;
    }

    // Construieste antetul, editorul unei descarcari si lista liniilor pregatite.
    private void initComponents() {
        JPanel header = new JPanel(new GridLayout(0, 2, 12, 10));
        UiStyle.formRow(header, "Comandă", order);
        UiStyle.formRow(header, "Data recepției", date);
        UiStyle.formRow(header, "Aviz", aviz);
        UiStyle.formRow(header, "Factură", factura);

        JPanel entry = new JPanel(new GridLayout(0, 2, 12, 10));
        UiStyle.formRow(entry, "Linie comandă", line);
        UiStyle.formRow(entry, "Rezervor compatibil", tank);
        UiStyle.formRow(entry, "Cantitate, litri", quantity);
        UiStyle.formRow(entry, "Preț achiziție fără TVA", price);

        JPanel lineButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lineButtons.add(add);
        lineButtons.add(remove);

        JPanel editor = new JPanel(new BorderLayout(0, 10));
        editor.add(entry, BorderLayout.NORTH);
        editor.add(lineButtons, BorderLayout.SOUTH);

        JPanel top = new JPanel(new BorderLayout(0, 20));
        top.add(header, BorderLayout.NORTH);
        top.add(editor, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(cancel);
        actions.add(save);

        JPanel content = UiStyle.card(new BorderLayout(0, 16));
        content.add(top, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);
    }

    // Leaga selectia in cascada si butoanele de editare locala.
    private void initListeners() {
        order.addActionListener(event -> loadOrderLines());
        line.addActionListener(event -> loadTanks());
        add.addActionListener(event -> addLine());
        remove.addActionListener(event -> removeLine());
        cancel.addActionListener(event -> dispose());
        save.addActionListener(event -> confirmDelivery());
    }

    // Completeaza fiecare comanda o singura data in lista de selectie.
    private void loadOrders() {
        Set<Long> added = new HashSet<>();

        for (ReceptieOptions.ComandaLinie item : options.getComenzi()) {
            if (added.add(item.getComandaId())) {
                String label = "#" + item.getComandaId() + " • " + item.getFurnizor();
                order.addItem(new Choice<>(item.getComandaId(), label));
            }
        }
    }

    // Afiseaza doar liniile comenzii curente si cantitatea ramasa.
    private void loadOrderLines() {
        line.removeAllItems();
        Long orderId = selectedValue(order);

        if (orderId == null) {
            return;
        }

        for (ReceptieOptions.ComandaLinie item : options.getComenzi()) {
            if (item.getComandaId().equals(orderId)) {
                String remaining = item.getRamas().stripTrailingZeros().toPlainString();
                line.addItem(new Choice<>(item, item.getProdus() + " • rămas " + remaining + " l"));
            }
        }
    }

    // Afiseaza numai rezervoarele statiei care contin carburantul liniei alese.
    private void loadTanks() {
        tank.removeAllItems();
        ReceptieOptions.ComandaLinie selected = selectedValue(line);

        if (selected == null) {
            return;
        }

        for (ReceptieOptions.Rezervor item : options.getRezervoare()) {
            if (item.getCarburantId().equals(selected.getCarburantId())) {
                String available = item.getLiber().stripTrailingZeros().toPlainString();
                tank.addItem(new Choice<>(item, "R" + item.getNumar() + " • liber " + available + " l"));
            }
        }
    }

    // Adauga o descarcare validata in lista locala, fara sa trimita inca un INSERT.
    private void addLine() {
        ReceptieOptions.ComandaLinie selected = selectedValue(line);
        ReceptieOptions.Rezervor reservoir = selectedValue(tank);
        BigDecimal received = UiStyle.number(quantity.getText(), 3);
        BigDecimal unitPrice = UiStyle.number(price.getText(), 2);

        if (selected == null || reservoir == null || received == null || unitPrice == null
                || received.signum() <= 0 || unitPrice.signum() <= 0) {

            UiStyle.warning(this, "Alege linia și rezervorul; cantitatea și prețul trebuie să fie pozitive.");
            return;
        }

        if (lines.size() >= 100 || !quantityFits(selected, reservoir, received)) {
            UiStyle.warning(this, "Cantitatea depășește comanda, spațiul rezervorului sau limita de 100 linii.");
            return;
        }

        lines.add(new LivrareRequest.Linie(selected.getLinieId(), reservoir.getId(), received, unitPrice));
        model.addRow(new Object[]{
                selected.getProdus(), "R" + reservoir.getNumar(), received, unitPrice, received.multiply(unitPrice)
        });

        order.setEnabled(false);
        quantity.setText("");
    }

    // Insumeaza descarcarile deja adaugate si returneaza daca noua cantitate incape.
    private boolean quantityFits(ReceptieOptions.ComandaLinie selected,
                                 ReceptieOptions.Rezervor reservoir,
                                 BigDecimal received) {

        BigDecimal orderedUsed = BigDecimal.ZERO;
        BigDecimal tankUsed = BigDecimal.ZERO;

        for (LivrareRequest.Linie item : lines) {
            if (item.getLinieComandaId().equals(selected.getLinieId())) {
                orderedUsed = orderedUsed.add(item.getCantitate());
            }
            if (item.getRezervorId().equals(reservoir.getId())) {
                tankUsed = tankUsed.add(item.getCantitate());
            }
        }

        return orderedUsed.add(received).compareTo(selected.getRamas()) <= 0
                && tankUsed.add(received).compareTo(reservoir.getLiber()) <= 0;
    }

    // Sterge linia selectata din formular si permite schimbarea comenzii daca lista devine goala.
    private void removeLine() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            return;
        }

        int source = table.convertRowIndexToModel(selected);
        lines.remove(source);
        model.removeRow(source);
        order.setEnabled(lines.isEmpty());
    }

    // Construieste DTO-ul complet pentru controller; verificarea tranzactionala ramane pe server.
    private void confirmDelivery() {
        Long orderId = selectedValue(order);
        LocalDate day = date.getDate();
        String avizNumber = aviz.getText().strip();
        String invoiceNumber = factura.getText().strip();

        if (orderId == null || lines.isEmpty() || day == null || day.isAfter(LocalDate.now())) {
            UiStyle.warning(this, "Alege comanda, adaugă descărcările și verifică data recepției.");
            return;
        }

        if (avizNumber.isEmpty() || invoiceNumber.isEmpty()
                || avizNumber.length() > 50 || invoiceNumber.length() > 50) {
            UiStyle.warning(this, "Avizul și factura sunt obligatorii, fiecare cu maximum 50 caractere.");
            return;
        }

        result = new LivrareRequest(orderId, day, avizNumber, invoiceNumber, List.copyOf(lines));
        dispose();
    }

    // Returneaza valoarea reala dintr-o optiune JComboBox, nu eticheta afisata.
    @SuppressWarnings("unchecked")
    private <T> T selectedValue(JComboBox<Choice<T>> combo) {
        Choice<T> selected = (Choice<T>) combo.getSelectedItem();
        return selected == null ? null : selected.getValue();
    }
}
