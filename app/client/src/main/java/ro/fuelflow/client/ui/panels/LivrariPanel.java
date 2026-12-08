package ro.fuelflow.client.ui.panels;

import ro.fuelflow.client.api.dto.livrari.LivrareResponse;
import ro.fuelflow.client.ui.components.DateField;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

// Afiseaza receptiile statiei si deschide formularul pentru comenzi existente.
public class LivrariPanel extends JPanel {

    private final DateField day = new DateField();
    private final JButton today = UiStyle.button("Azi", false);
    private final JButton receive = UiStyle.button("Recepție nouă", true);
    private final JLabel status = UiStyle.muted("Recepțiile stației pentru ziua selectată.");
    private final DefaultTableModel model = UiStyle.model(
            "Livrare", "Comandă", "Data", "Furnizor", "Aviz", "Factură", "Litri", "Valoare achiziție"
    );
    private final JTable table = UiStyle.table(model);

    private boolean ready;
    private boolean busy;
    private Runnable onLoad = () -> {
    };
    private Runnable onReceive = () -> {
    };

    // StatieController creeaza panoul si LivrariController ii leaga actiunile.
    public LivrariPanel() {
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(day);
        bar.add(today);
        bar.add(receive);

        JPanel heading = new JPanel(new BorderLayout(0, 14));
        heading.setOpaque(false);
        heading.add(UiStyle.title("Recepții de carburant"), BorderLayout.NORTH);
        heading.add(bar, BorderLayout.SOUTH);

        add(heading, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        day.onSubmit(() -> onLoad.run());
        today.addActionListener(event -> {
            day.setDate(LocalDate.now());
            onLoad.run();
        });
        receive.addActionListener(event -> onReceive.run());
        receive.setEnabled(false);
    }

    // Returneaza controllerului data ceruta sau null pentru un formular incomplet.
    public LocalDate day() {
        LocalDate value = day.getDate();
        if (value == null) {
            showStatus("Completează o zi, lună și an valide.");
        }
        return value;
    }

    // Selecteaza ziua receptiei tocmai salvate.
    public void setDay(LocalDate value) {
        day.setDate(value);
    }

    // Primeste istoricul; date identice nu refac tabelul.
    public void showRows(LivrareResponse[] rows) {
        Object[][] data = new Object[rows.length][];

        for (int index = 0; index < rows.length; index++) {
            LivrareResponse delivery = rows[index];
            data[index] = new Object[]{
                    delivery.getId(), delivery.getComandaId(), delivery.getData(),
                    delivery.getFurnizor(), delivery.getAviz(), delivery.getFactura(),
                    delivery.getCantitate(), delivery.getValoare()
            };
        }

        if (!UiStyle.sameRows(model, data)) {
            UiStyle.clearSelection(table);
            UiStyle.fillRows(model, data);
        }

        showStatus(rows.length + " recepții");
    }

    // Indica daca optiunile de receptie au fost citite cu succes de controller.
    public void setReady(boolean value) {
        ready = value;
        receive.setEnabled(ready && !busy);
    }

    // Blocheaza operatiile pana termina cererea curenta.
    public void setBusy(boolean value) {
        busy = value;
        day.setInputEnabled(!value);
        today.setEnabled(!value);
        receive.setEnabled(!value && ready);
    }

    // Goleste istoricul si invalideaza optiunile cand panoul nu mai este activ.
    public void clearData() {
        UiStyle.clearSelection(table);
        model.setRowCount(0);
        ready = false;
        receive.setEnabled(false);
    }

    // Afiseaza starea citirii sau a receptiei.
    public void showStatus(String text) {
        status.setText(text);
        status.setToolTipText(text);
    }

    // Primeste metoda de recitire a zilei selectate.
    public void onLoad(Runnable callback) {
        onLoad = callback;
    }

    // Primeste metoda de deschidere a formularului de receptie.
    public void onReceive(Runnable callback) {
        onReceive = callback;
    }
}
