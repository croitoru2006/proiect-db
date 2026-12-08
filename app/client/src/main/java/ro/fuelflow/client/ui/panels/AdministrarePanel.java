package ro.fuelflow.client.ui.panels;

import ro.fuelflow.client.api.dto.admin.TabelResponse;
import ro.fuelflow.client.ui.components.TabelPanel;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

// Selectia categoriei si tabelul de administrare; nu contine SQL sau acces HTTP.
public class AdministrarePanel extends JPanel {

    private final String[] resources = {"statii", "angajati", "furnizori", "carburanti", "tipuri-conector", "rezervoare", "pompe", "duze", "statii-ev", "conectori"};
    private final JComboBox<String> resource = new JComboBox<>(new String[]{"Stații", "Personal", "Furnizori", "Carburanți", "Tipuri conector", "Rezervoare", "Pompe", "Duze", "Stații EV", "Conectori"});
    private final TabelPanel table = new TabelPanel();
    private final JButton create = UiStyle.button("Adaugă", true), edit = UiStyle.button("Modifică", false);
    private final JLabel status = UiStyle.muted(" ");
    private final JTextField search = UiStyle.field("", 16);
    private final boolean stationSelected;
    private boolean ready, busy;
    private Runnable onLoad = () -> {
    };

    // StatieController stabileste daca exista un context concret de statie pentru echipamente.
    public AdministrarePanel(boolean stationSelected) {
        this.stationSelected = stationSelected;
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(resource);
        actions.add(create);
        actions.add(edit);
        actions.add(new JLabel("Caută"));
        actions.add(search);
        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(UiStyle.title("Administrare"), BorderLayout.NORTH);
        top.add(actions, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(table, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        resource.addActionListener(event -> {
            ready = false;
            table.clearData();
            updateButtons();
            onLoad.run();
        });
        search.addActionListener(event -> table.filter(search.getText()));
        table.onSelect(this::updateButtons);
        updateButtons();
    }

    // Returneaza categoria fixata de meniul aplicatiei.
    public String resource() {
        return resources[resource.getSelectedIndex()];
    }

    // Echipamentele se administreaza numai dupa alegerea statiei in antet.
    public boolean available() {
        return resource.getSelectedIndex() < 5 || stationSelected;
    }

    // Returneaza datele selectiei pentru un formular de editare.
    public Map<String, String> selected() {
        return table.selected();
    }

    // Controllerul afiseaza rezultatul si activeaza formularele dupa citirea referintelor.
    public void showData(TabelResponse rows) {
        table.showData(rows);
        ready = true;
        updateButtons();
        showStatus(" ");
    }

    // Pastreaza butoanele inactive cand nu exista selectie, context sau date complete.
    private void updateButtons() {
        create.setEnabled(ready && !busy && available());
        edit.setEnabled(ready && !busy && available() && !table.selected().isEmpty());
    }

    // Numai actiunile explicite blocheaza butoanele; polling-ul ramane discret.
    public void setBusy(boolean value) {
        busy = value;
        resource.setEnabled(!value);
        updateButtons();
    }

    // Navigation elimina datele sesiunii la parasirea categoriei.
    public void clearData() {
        table.clearData();
        ready = false;
        updateButtons();
    }

    // Afiseaza doar mesajele relevante pentru operatia curenta.
    public void showStatus(String text) {
        status.setText(text);
    }

    // Controllerul reciteste categoria dupa schimbarea selectorului.
    public void onLoad(Runnable callback) {
        onLoad = callback;
    }

    // Controllerul leaga formularul unei inregistrari noi.
    public void onCreate(Runnable callback) {
        create.addActionListener(event -> callback.run());
    }

    // Controllerul leaga formularul inregistrarii selectate.
    public void onEdit(Runnable callback) {
        edit.addActionListener(event -> callback.run());
    }
}
