package ro.fuelflow.client.ui.panels;

import ro.fuelflow.client.api.dto.manager.DashboardResponse;
import ro.fuelflow.client.api.dto.manager.StocResponse;
import ro.fuelflow.client.ui.style.UiStyle;
import ro.fuelflow.client.ui.components.DateField;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

// Dashboardul unei statii sau al retelei: indicatori financiari zilnici si situatia operationala curenta.
public class ManagerDashboardPanel extends JPanel {

    private final JLabel heading = UiStyle.title("Dashboard");
    private final DateField day = new DateField();
    private Runnable onLoad = () -> {
    };
    private final JLabel[] values = new JLabel[6];
    private final JLabel payment = UiStyle.muted(" ");
    private final JLabel status = UiStyle.muted("Se încarcă situația stației...");
    private final DefaultTableModel products = UiStyle.model("Produs", "Unitate", "Vânzări", "Cantitate", "Valoare");
    private final DefaultTableModel activity = UiStyle.model("Angajat", "Bonuri", "Încasări");
    private final DefaultTableModel orders = UiStyle.model("Comandă", "Furnizor", "Data", "Comandat, l", "Livrat, l", "Rămas, l");
    private final DefaultTableModel alerts = UiStyle.model("Rezervor", "Produs", "Stoc, l", "Minim, l", "Spațiu, l");
    private final Map<DefaultTableModel, JTable> views = new HashMap<>();

    // Reteaua afiseaza sumarul financiar; detaliile operationale se consulta dupa selectarea unei statii.
    public ManagerDashboardPanel(boolean network) {
        setLayout(new BorderLayout(0, 18));
        setOpaque(false);
        String[] names = {"Încasări", "Bonuri valide", "Vânzări încasate", "Comenzi deschise acum", "Alerte de stoc acum", "Incidente active acum"};
        JPanel cards = new JPanel(new GridLayout(2, 3, 12, 12));
        cards.setOpaque(false);
        for (int index = 0; index < names.length; index++) {
            JPanel card = UiStyle.card(new BorderLayout(0, 10));
            values[index] = UiStyle.title("—");
            values[index].setForeground(index >= 4 ? UiStyle.RED : UiStyle.ACCENT);
            card.add(UiStyle.muted(names[index]), BorderLayout.NORTH);
            card.add(values[index], BorderLayout.CENTER);
            cards.add(card);
        }
        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        JButton today = UiStyle.button("Azi", false);
        today.addActionListener(event -> {
            day.setDate(LocalDate.now());
            onLoad.run();
        });
        day.onSubmit(() -> onLoad.run());
        JPanel dateBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        dateBar.setOpaque(false);
        dateBar.add(day);
        dateBar.add(today);
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setOpaque(false);
        titleBar.add(heading, BorderLayout.WEST);
        titleBar.add(dateBar, BorderLayout.EAST);
        top.add(titleBar, BorderLayout.NORTH);
        top.add(cards, BorderLayout.CENTER);
        top.add(payment, BorderLayout.SOUTH);

        JTabbedPane tables = new JTabbedPane();
        tables.addTab("Vânzări pe produse", view(products));
        tables.addTab("Activitatea angajaților", view(activity));
        if (!network) {
            tables.addTab("Comenzi în așteptare", view(orders));
            tables.addTab("Alerte de stoc", view(alerts));
        } else {
            views.put(orders, UiStyle.table(orders));
            views.put(alerts, UiStyle.table(alerts));
        }

        add(top, BorderLayout.NORTH);
        add(tables, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    // Retine tabelul fiecarui model pentru golirea corecta a selectiei la navigare si actualizare.
    private JScrollPane view(DefaultTableModel model) {
        JTable table = UiStyle.table(model);
        views.put(model, table);
        return new JScrollPane(table);
    }

    // Completeaza sumarul primit de la server; numai tabelele cu date schimbate sunt refacute.
    public void showData(DashboardResponse data) {
        heading.setText("Dashboard • " + data.getZi().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        String[] formatted = {UiStyle.money(data.getIncasari()), Long.toString(data.getBonuri()),
                Long.toString(data.getVanzari()), Long.toString(data.getComenziDeschise()),
                Long.toString(data.getAlerte()), Long.toString(data.getIncidente())};
        for (int index = 0; index < values.length; index++) {
            values[index].setText(formatted[index]);
        }
        payment.setText("Numerar: " + UiStyle.money(data.getNumerar()) + "   •   Card: " + UiStyle.money(data.getCard())
        );

        Object[][] productRows = data.getProduse().stream().map(item -> new Object[]{
                item.getProdus(), item.getUnitate(), item.getVanzari(), item.getCantitate(), item.getValoare()
        }).toArray(Object[][]::new);
        Object[][] activityRows = data.getActivitate().stream().map(item -> new Object[]{
                item.getAngajat(), item.getBonuri(), item.getIncasari()
        }).toArray(Object[][]::new);
        Object[][] orderRows = data.getComenzi().stream().map(item -> new Object[]{
                item.getId(), item.getFurnizor(), item.getData(), item.getComandat(), item.getLivrat(), item.getRamas()
        }).toArray(Object[][]::new);
        Object[][] alertRows = data.getStocuri().stream().filter(StocResponse::isAlerta).map(item -> new Object[]{
                item.getNumar(), item.getProdus(), item.getStoc(), item.getMinim(), item.getLiber()
        }).toArray(Object[][]::new);
        replace(products, productRows);
        replace(activity, activityRows);
        replace(orders, orderRows);
        replace(alerts, alertRows);
        showStatus(" ");
    }

    // Pastreaza continutul identic, evitand actualizarea vizuala inutila la polling.
    private void replace(DefaultTableModel model, Object[][] rows) {
        if (!UiStyle.sameRows(model, rows)) {
            UiStyle.clearSelection(views.get(model));
            UiStyle.fillRows(model, rows);
        }
    }

    // Navigation elimina datele sesiunii cand panoul este parasit.
    public void clearData() {
        for (JLabel label : values) {
            label.setText("—");
        }
        for (DefaultTableModel model : new DefaultTableModel[]{products, activity, orders, alerts}) {
            UiStyle.clearSelection(views.get(model));
            model.setRowCount(0);
        }
        payment.setText(" ");
    }

    // Afiseaza un refuz HTTP primit de TaskRunner.
    public void showStatus(String text) {
        status.setText(text);
    }

    // Dashboardul managerului consulta o singura zi; intervalele apartin rapoartelor administratorului.
    public LocalDate day() {
        return day.getDate();
    }

    // Controllerul reciteste indicatorii cand se schimba ziua aleasa.
    public void onLoad(Runnable callback) {
        onLoad = callback;
    }
}
