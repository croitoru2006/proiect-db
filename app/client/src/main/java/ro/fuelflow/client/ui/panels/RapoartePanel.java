package ro.fuelflow.client.ui.panels;

import ro.fuelflow.client.api.dto.admin.RaportResponse;
import ro.fuelflow.client.api.dto.admin.TabelResponse;
import ro.fuelflow.client.ui.components.DateField;
import ro.fuelflow.client.ui.components.TabelPanel;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

// Intervalul si rezultatele unui raport cerut explicit de admin; nu exista polling pe rapoarte.
public class RapoartePanel extends JPanel {

    private final DateField from = new DateField();
    private final DateField to = new DateField();
    private final JComboBox<String> period = new JComboBox<>(new String[]{"Azi", "Ieri", "Luna aceasta", "Luna trecută", "Personalizat"});
    private final JButton generate = UiStyle.button("Generează raport", true);
    private final JButton export = UiStyle.button("Export CSV", false);
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel summary = UiStyle.title("Rapoarte");
    private final JLabel status = UiStyle.muted(" ");

    // StatieController creeaza panoul numai pentru administrator.
    public RapoartePanel() {
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setOpaque(false);
        controls.add(new JLabel("De la"));
        controls.add(from);
        controls.add(new JLabel("Până la"));
        controls.add(to);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(period);
        actions.add(generate);
        actions.add(export);
        JPanel filters = new JPanel(new BorderLayout(0, 10));
        filters.setOpaque(false);
        filters.add(controls, BorderLayout.NORTH);
        filters.add(actions, BorderLayout.SOUTH);
        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(summary, BorderLayout.NORTH);
        top.add(filters, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        export.setEnabled(false);
        period.addActionListener(event -> selectPeriod());
        from.onSubmit(() -> period.setSelectedIndex(4));
        to.onSubmit(() -> period.setSelectedIndex(4));
    }

    // Completeaza intervalele uzuale; alegerea personalizata pastreaza ambele date editabile.
    private void selectPeriod() {
        LocalDate today = LocalDate.now();
        switch (period.getSelectedIndex()) {
            case 0 -> {
                from.setDate(today);
                to.setDate(today);
            }
            case 1 -> {
                from.setDate(today.minusDays(1));
                to.setDate(today.minusDays(1));
            }
            case 2 -> {
                from.setDate(today.withDayOfMonth(1));
                to.setDate(today);
            }
            case 3 -> {
                LocalDate last = today.withDayOfMonth(1).minusDays(1);
                from.setDate(last.withDayOfMonth(1));
                to.setDate(last);
            }
            default -> {
            }
        }
    }

    // Returneaza inceputul intervalului sau null pentru un an invalid.
    public LocalDate from() {
        return from.getDate();
    }

    // Returneaza sfarsitul inclusiv al intervalului.
    public LocalDate to() {
        return to.getDate();
    }

    // Afiseaza raportul ca rezultat stabil; modificarile ulterioare din baza cer o noua generare.
    public void showReport(RaportResponse report) {
        var total = report.getSumar();
        summary.setText("Încasări: " + UiStyle.money(total.getIncasari()) + " • " + total.getBonuri()
                + (total.getBonuri() == 1 ? " bon • " : " bonuri • ") + total.getVanzari()
                + (total.getVanzari() == 1 ? " vânzare" : " vânzări"));
        tabs.removeAll();
        for (var section : report.getSectiuni()) {
            TabelPanel table = new TabelPanel();
            table.showData(section.getTabel());
            tabs.addTab(section.getTitlu(), table);
        }
        var dateFormat = java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy");
        status.setText(report.getDeLa().format(dateFormat) + " – " + report.getPanaLa().format(dateFormat)
                + " • Numerar: " + UiStyle.money(total.getNumerar()) + " • Card: " + UiStyle.money(total.getCard()));
        export.setEnabled(true);
    }

    // Returneaza tabelul vizibil pentru export, fara repetarea interogarilor.
    public TabelResponse selectedTable() {
        return tabs.getSelectedComponent() instanceof TabelPanel table ? table.data() : null;
    }

    // Blocheaza numai operatiile explicite de generare.
    public void setBusy(boolean busy) {
        period.setEnabled(!busy);
        from.setInputEnabled(!busy);
        to.setInputEnabled(!busy);
        generate.setEnabled(!busy);
        export.setEnabled(!busy && tabs.getTabCount() > 0);
    }

    // Elimina raportul la iesirea din sesiune sau schimbarea statiei.
    public void clearData() {
        tabs.removeAll();
        export.setEnabled(false);
        summary.setText("Rapoarte");
        status.setText(" ");
    }

    // Afiseaza problema de validare ori comunicare.
    public void showStatus(String text) {
        status.setText(text);
    }

    // Controllerul leaga generarea raportului la buton.
    public void onGenerate(Runnable callback) {
        generate.addActionListener(event -> callback.run());
    }

    // Controllerul leaga salvarea tabelului curent.
    public void onExport(Runnable callback) {
        export.addActionListener(event -> callback.run());
    }
}
