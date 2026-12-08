package ro.fuelflow.client.ui.panels;

import ro.fuelflow.client.api.dto.bonuri.BonResponse;
import ro.fuelflow.client.ui.components.DateField;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Afiseaza bonurile permise rolului si selectia pentru consultare sau anulare; nu executa HTTP.
public class BonuriPanel extends JPanel {

    private final DateField day = new DateField();
    private final JButton today = UiStyle.button("Azi", false);
    private final JButton details = UiStyle.button("Vezi bonul", true);
    private final JButton cancel = UiStyle.button("Anulează bonul", false);
    private final JLabel status = UiStyle.muted("Bonurile emise de tine în ziua selectată.");

    private final DefaultTableModel model = UiStyle.model("Bon", "Data / ora", "Total", "Numerar", "Card", "Stare");
    private final JTable table = UiStyle.table(model);
    private List<BonResponse> rows = List.of();
    private boolean busy;

    private Runnable onLoad = () -> {
    };
    private Runnable onDetails = () -> {
    };
    private Runnable onCancel = () -> {
    };

    // Varianta operatorului afiseaza istoricul propriu.
    public BonuriPanel() {
        this(false);
    }

    // Administratorul vede toate bonurile statiei selectate, iar operatorii doar bonurile proprii.
    public BonuriPanel(boolean admin) {
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(day);
        bar.add(today);
        bar.add(details);
        bar.add(cancel);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(UiStyle.title(admin ? "Bonurile stației" : "Bonurile mele"), BorderLayout.NORTH);
        top.add(bar, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        if (admin) {
            status.setText(" ");
        }
        initListeners();
        updateButtons();
    }

    // Leaga selectia si butoanele de callback-urile controllerului.
    private void initListeners() {
        day.onSubmit(() -> onLoad.run());
        today.addActionListener(event -> {
            day.setDate(LocalDate.now());
            onLoad.run();
        });
        details.addActionListener(event -> onDetails.run());
        cancel.addActionListener(event -> onCancel.run());
        table.getSelectionModel().addListSelectionListener(event -> updateButtons());
        table.addMouseListener(new MouseAdapter() {
            // Dublul click deschide acelasi bon ca butonul de consultare.
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && !busy) {
                    onDetails.run();
                }
            }
        });
    }

    // Returneaza bonul selectat catre controller, inclusiv dupa sortarea tabelului.
    public BonResponse selected() {
        int view = table.getSelectedRow();
        return view < 0 ? null : rows.get(table.convertRowIndexToModel(view));
    }

    // Returneaza data pentru GET sau null daca formularul nu contine o data valida.
    public LocalDate day() {
        LocalDate value = day.getDate();
        if (value == null) {
            showStatus("Completează o zi, lună și an valide.");
        }
        return value;
    }

    // Actualizeaza numai datele modificate si restaureaza selectia, fara golire la fiecare polling.
    public void showRows(BonResponse[] updated) {
        Object[][] data = new Object[updated.length][];
        BigDecimal total = BigDecimal.ZERO;

        for (int index = 0; index < updated.length; index++) {
            BonResponse receipt = updated[index];
            data[index] = new Object[]{
                    receipt.getNumar(), receipt.getDataOra(), receipt.getTotal(),
                    receipt.getNumerar(), receipt.getCard(), receipt.getStare()
            };
            if ("valid".equals(receipt.getStare())) {
                total = total.add(receipt.getTotal());
            }
        }

        if (!UiStyle.sameRows(model, data)) {
            Long selectedId = selected() == null ? null : selected().getId();
            UiStyle.clearSelection(table);
            rows = List.of(updated);
            UiStyle.fillRows(model, data);
            restoreSelection(selectedId);
        } else {
            rows = List.of(updated);
        }

        showStatus(rows.size() + " bonuri • Încasări: " + UiStyle.money(total));
        updateButtons();
    }

    // Reselecteaza acelasi ID dupa o modificare reala a istoricului.
    private void restoreSelection(Long id) {
        for (int index = 0; index < rows.size(); index++) {
            if (rows.get(index).getId().equals(id)) {
                int view = table.convertRowIndexToView(index);
                table.setRowSelectionInterval(view, view);
                return;
            }
        }
    }

    // Activeaza actiunile potrivite starii bonului si cererii in curs.
    private void updateButtons() {
        BonResponse receipt = selected();
        details.setEnabled(!busy && receipt != null);
        cancel.setEnabled(!busy && receipt != null && "valid".equals(receipt.getStare()));
    }

    // Goleste datele cand navigarea paraseste panoul sau sesiunea se inchide.
    public void clearData() {
        UiStyle.clearSelection(table);
        rows = List.of();
        model.setRowCount(0);
    }

    // TaskRunner blocheaza butoanele pana termina cererea curenta.
    public void setBusy(boolean value) {
        busy = value;
        day.setInputEnabled(!value);
        today.setEnabled(!value);
        updateButtons();
    }

    // Afiseaza mesajul controllerului sau sumarul istoricului.
    public void showStatus(String text) {
        status.setText(text);
        status.setToolTipText(text);
    }

    // Primeste actiunea de recitire a zilei.
    public void onLoad(Runnable callback) {
        onLoad = callback;
    }

    // Primeste actiunea de consultare a bonului.
    public void onDetails(Runnable callback) {
        onDetails = callback;
    }

    // Primeste actiunea de anulare a bonului.
    public void onCancel(Runnable callback) {
        onCancel = callback;
    }
}
