package ro.fuelflow.client.ui.panels;

import ro.fuelflow.client.api.dto.bonuri.BonResponse;
import ro.fuelflow.client.api.dto.vanzari.VanzareResponse;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

// Afiseaza cardurile, selectia si marcajele temporare; controllerul se ocupa de HTTP si polling.
public class VanzariPanel extends JPanel {

    private final JPanel list = new JPanel();
    private final JScrollPane scroll = new JScrollPane(list);
    private final JTextField search = UiStyle.field("", 18);
    private final JComboBox<String> type = new JComboBox<>(
            new String[]{"Toate vânzările", "Carburant", "Electric"}
    );

    private final JLabel status = UiStyle.muted("Se încarcă vânzările...");
    private final JLabel count = UiStyle.muted("Nicio vânzare selectată");
    private final JLabel total = UiStyle.title("0,00 lei");
    private final JButton pay = UiStyle.button("Încasează și emite bon", true);
    private final JButton report = UiStyle.button("Raportează neplată", false);

    private final Set<String> selectedKeys = new HashSet<>();
    private final Set<String> returnedKeys = new HashSet<>();
    private List<VanzareResponse> rows = List.of();
    private boolean busy;

    private Runnable onPay = () -> {
    };
    private Runnable onReport = () -> {
    };

    // ClientApplication creeaza panoul pentru sesiunea casierului autentificat.
    public VanzariPanel() {
        initComponents();
        initListeners();
        updateSelection();
    }

    // Construieste lista derulabila si zona de incasare, fara cereri catre server.
    private void initComponents() {
        setLayout(new BorderLayout(18, 18));
        setOpaque(false);

        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(UiStyle.BACKGROUND);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UiStyle.BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(24);

        add(createHeading(), BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(createCart(), BorderLayout.EAST);
        add(status, BorderLayout.SOUTH);
    }

    // Returneaza titlul si filtrele folosite doar pentru afisarea listei locale.
    private JPanel createHeading() {
        JPanel filters = new JPanel(new BorderLayout(12, 0));
        filters.setOpaque(false);
        filters.add(new JLabel("Caută"), BorderLayout.WEST);
        filters.add(search, BorderLayout.CENTER);
        filters.add(type, BorderLayout.EAST);
        search.setToolTipText("Produs, pompă, stație EV sau ID vânzare");

        JPanel heading = new JPanel(new BorderLayout(0, 14));
        heading.setOpaque(false);
        heading.add(UiStyle.title("Vânzări de încasat"), BorderLayout.NORTH);
        heading.add(filters, BorderLayout.SOUTH);
        return heading;
    }

    // Returneaza sumarul selectiei si butoanele legate ulterior de controller.
    private JPanel createCart() {
        JPanel labels = new JPanel(new GridLayout(0, 1, 0, 12));
        labels.setOpaque(false);
        labels.add(UiStyle.muted("ÎNCASARE"));
        labels.add(count);
        labels.add(total);
        labels.add(UiStyle.muted("Prețurile includ TVA"));

        JPanel actions = new JPanel(new GridLayout(0, 1, 0, 10));
        actions.setOpaque(false);
        actions.add(pay);
        actions.add(report);

        JPanel cart = UiStyle.card(new BorderLayout(0, 18));
        cart.setPreferredSize(new Dimension(275, 100));
        cart.add(labels, BorderLayout.NORTH);
        cart.add(actions, BorderLayout.SOUTH);
        return cart;
    }

    // Leaga cautarea locala si actiunile; selectia este multipla, prin carduri si butoane.
    private void initListeners() {
        pay.addActionListener(event -> onPay.run());
        report.addActionListener(event -> onReport.run());
        type.addActionListener(event -> render());

        search.getDocument().addDocumentListener(new DocumentListener() {
            // Swing cere refiltrarea cand se adauga text.
            @Override
            public void insertUpdate(DocumentEvent event) {
                render();
            }

            // Swing cere refiltrarea cand se sterge text.
            @Override
            public void removeUpdate(DocumentEvent event) {
                render();
            }

            // Pastreaza aceeasi reactie pentru celelalte modificari ale documentului.
            @Override
            public void changedUpdate(DocumentEvent event) {
                render();
            }
        });
    }

    // Construieste cheia care separa ID-urile de alimentare de cele EV.
    private String key(VanzareResponse sale) {
        return sale.getTip() + ":" + sale.getIdVanzare();
    }

    // Reconstruieste afisarea numai la date sau filtre schimbate; pastreaza pozitia de derulare.
    private void render() {
        Point position = scroll.getViewport().getViewPosition();
        list.removeAll();

        String query = search.getText().strip().toLowerCase(Locale.ROOT);
        int visible = 0;

        for (VanzareResponse sale : rows) {
            if (matches(sale, query)) {
                list.add(createSaleCard(sale));
                list.add(Box.createVerticalStrut(10));
                visible++;
            }
        }

        if (visible == 0) {
            JPanel empty = UiStyle.card(new BorderLayout());
            String message = rows.isEmpty()
                    ? "Nu sunt vânzări de încasat. Lista se actualizează automat."
                    : "Nu există rezultate pentru filtrul ales.";
            empty.add(UiStyle.muted(message));
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
            list.add(empty);
        }

        updateSelection();
        list.revalidate();
        list.repaint();
        SwingUtilities.invokeLater(() -> scroll.getViewport().setViewPosition(position));
    }

    // Returneaza daca o vanzare corespunde cautarii si tipului ales.
    private boolean matches(VanzareResponse sale, String query) {
        boolean electric = "INCARCARE_EV".equals(sale.getTip());
        String equipment = (electric ? "Stație EV " : "Pompă ") + sale.getNumarEchipament();
        String text = sale.getProdus() + " " + equipment + " " + sale.getIdVanzare();

        boolean correctType = type.getSelectedIndex() == 0
                || (type.getSelectedIndex() == 1 && !electric)
                || (type.getSelectedIndex() == 2 && electric);

        return correctType && text.toLowerCase(Locale.ROOT).contains(query);
    }

    // Creeaza un card selectabil si returneaza componenta catre lista verticala.
    private JPanel createSaleCard(VanzareResponse sale) {
        JPanel card = UiStyle.card(new BorderLayout(12, 0));
        card.setPreferredSize(new Dimension(450, 184));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 184));

        JLabel amount = new JLabel(UiStyle.money(sale.getValoare()));
        amount.setFont(new Font("Segoe UI", Font.BOLD, 22));
        amount.setForeground("INCARCARE_EV".equals(sale.getTip()) ? new Color(37, 99, 235) : UiStyle.GREEN);

        JButton select = UiStyle.button("Selectează", false);
        Runnable toggle = () -> {
            String key = key(sale);
            if (!selectedKeys.remove(key)) {
                selectedKeys.add(key);
            }
            updateCard(card, select, sale);
            updateSelection();
        };

        select.addActionListener(event -> toggle.run());

        JPanel actions = new JPanel(new GridLayout(2, 1, 0, 12));
        actions.setOpaque(false);
        actions.add(amount);
        actions.add(select);

        card.add(createDetails(sale), BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        updateCard(card, select, sale);
        selectOnClick(card, toggle);
        return card;
    }

    // Returneaza produsul, sursa, cantitatea si marcajele, fara logica de incasare.
    private JPanel createDetails(VanzareResponse sale) {
        boolean electric = "INCARCARE_EV".equals(sale.getTip());
        String equipment = (electric ? "Stație EV " : "Pompă ") + sale.getNumarEchipament();
        String point = (electric ? "Conector " : "Duză ") + sale.getNumarDuza();
        String quantity = sale.getCantitate().stripTrailingZeros().toPlainString();
        String time = sale.getDataOra().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));

        JLabel origin = new JLabel(equipment + "  •  " + point);
        origin.setFont(new Font("Segoe UI", Font.BOLD, 20));
        origin.setForeground(UiStyle.TEXT);

        JLabel name = new JLabel(sale.getProdus());
        name.setFont(new Font("Segoe UI", Font.BOLD, 18));
        name.setForeground(UiStyle.TEXT);

        JLabel volume = new JLabel(quantity + " " + sale.getUnitate() + " × " + UiStyle.money(sale.getPretUnitar()));
        volume.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        volume.setForeground(UiStyle.TEXT);

        JLabel note = UiStyle.muted(time + "  •  #" + sale.getIdVanzare());
        note.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JPanel details = new JPanel(new GridLayout(0, 1, 0, 6));
        details.setOpaque(false);
        details.add(origin);
        details.add(name);
        details.add(volume);
        details.add(note);

        if (returnedKeys.contains(key(sale))) {
            JLabel cancelled = new JLabel("Bon anulat");
            cancelled.setForeground(UiStyle.RED);
            cancelled.setFont(new Font("Segoe UI", Font.BOLD, 15));
            details.add(cancelled);
        }
        return details;
    }

    // Actualizeaza numai aspectul cardului apasat.
    private void updateCard(JPanel card, JButton button, VanzareResponse sale) {
        boolean selected = selectedKeys.contains(key(sale));
        card.setBackground(selected ? UiStyle.SELECTED : Color.WHITE);
        button.setText(selected ? "Selectată ✓" : "Selectează");
    }

    // Face etichetele cardului apasabile; butonul are deja propriul listener.
    private void selectOnClick(Component component, Runnable toggle) {
        if (component instanceof AbstractButton) {
            return;
        }

        component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        component.addMouseListener(new MouseAdapter() {
            // Swing trimite clickul catre aceeasi selectie folosita de buton.
            @Override
            public void mouseClicked(MouseEvent event) {
                toggle.run();
            }
        });

        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                selectOnClick(child, toggle);
            }
        }
    }

    // Returneaza selectia catre controller, inclusiv cardurile ascunse temporar de un filtru.
    public List<VanzareResponse> selected() {
        List<VanzareResponse> selected = new ArrayList<>();
        for (VanzareResponse sale : rows) {
            if (selectedKeys.contains(key(sale))) {
                selected.add(sale);
            }
        }
        return selected;
    }

    // Calculeaza sumarul vizual din preturile inghetate; serverul verifica separat totalul real.
    private void updateSelection() {
        List<VanzareResponse> selected = selected();
        BigDecimal value = BigDecimal.ZERO;

        for (VanzareResponse sale : selected) {
            value = value.add(sale.getValoare());
        }

        count.setText(selected.size() + " vânzări selectate");
        total.setText(UiStyle.money(value));
        pay.setEnabled(!busy && !selected.isEmpty());
        report.setEnabled(!busy && !selected.isEmpty());
    }

    // Primeste polling-ul; date identice nu refac deloc componentele, pentru a evita flash-ul.
    public void showRows(VanzareResponse[] updated) {
        List<VanzareResponse> next = List.of(updated);

        if (!rows.equals(next)) {
            rows = next;
            Set<String> available = new HashSet<>();
            for (VanzareResponse sale : rows) {
                available.add(key(sale));
            }
            selectedKeys.retainAll(available);
            render();
        }

        showStatus("Automat, la 3 secunde");
    }

    // BonuriController furnizeaza liniile anulate; marcajele exista doar in aceasta sesiune de client.
    public void markReturned(List<BonResponse.Linie> lines) {
        for (BonResponse.Linie line : lines) {
            returnedKeys.add(line.getTip() + ":" + line.getIdVanzare());
        }
        render();
    }

    // Goleste selectia la parasirea panoului; marcajele bonurilor anulate raman in memorie.
    public void clearData() {
        rows = List.of();
        selectedKeys.clear();
        render();
    }

    // Blocheaza operatiile concurente; cardurile pot fi selectate si in timpul unui GET.
    public void setBusy(boolean value) {
        busy = value;
        updateSelection();
    }

    // Afiseaza mesajul primit de la controller sau TaskRunner.
    public void showStatus(String text) {
        status.setText(text);
        status.setToolTipText(text);
    }

    // Primeste actiunea de deschidere a dialogului de plata.
    public void onPay(Runnable action) {
        onPay = action;
    }

    // Primeste actiunea de raportare a unei neplati.
    public void onReport(Runnable action) {
        onReport = action;
    }
}
