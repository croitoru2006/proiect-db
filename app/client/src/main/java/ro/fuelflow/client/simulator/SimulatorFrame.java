package ro.fuelflow.client.simulator;

import ro.fuelflow.client.simulator.dto.SimulatorOptions;
import ro.fuelflow.client.ui.style.UiStyle;
import ro.fuelflow.client.ui.style.UiStyle.Choice;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

// Fereastra auxiliara: pompe in stanga, duze in dreapta si afisaj de cantitate/valoare.
public class SimulatorFrame extends JFrame {

    private final JComboBox<Choice<SimulatorOptions.Statie>> stations = new JComboBox<>();
    private final JComboBox<String> type = new JComboBox<>(new String[]{"Carburant", "Electric"});
    private final JPanel equipment = new JPanel();
    private final JPanel points = new JPanel();
    private final JLabel quantity = UiStyle.title("0.000 l");
    private final JLabel total = UiStyle.title("0,00 lei");
    private final JLabel detail = UiStyle.muted("Alege stația și punctul de alimentare.");
    private final JLabel status = UiStyle.muted("Se încarcă echipamentele...");
    private final JButton hold = UiStyle.button("Ține apăsat pentru alimentare", true);
    private final JButton finish = UiStyle.button("Fin alimentare", true);
    private final JButton reset = UiStyle.button("Renunță la simulare", false);

    private SimulatorOptions options;
    private SimulatorOptions.Punct selectedPoint;
    private boolean updating;
    private boolean busy;
    private boolean pending;
    private final List<JButton> choices = new ArrayList<>();

    private Consumer<SimulatorOptions.Punct> onSelection = point -> {
    };
    private Consumer<Boolean> onHold = pressed -> {
    };
    private Runnable onFinish = () -> {
    };
    private Runnable onReset = () -> {
    };

    // SimulatorApplication creeaza fereastra; aceasta nu cunoaste API-uri sau sesiuni de casier.
    public SimulatorFrame() {
        setTitle("FuelFlow • Simulator echipamente");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setSize(950, 720);
        setMinimumSize(new Dimension(820, 600));
        setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout(16, 16));
        content.setBackground(UiStyle.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        content.add(createHeader(), BorderLayout.NORTH);
        content.add(createEquipmentArea(), BorderLayout.CENTER);
        content.add(createDisplay(), BorderLayout.SOUTH);
        setContentPane(content);
        initListeners();
        updateButtons();
    }

    // Returneaza antetul cu statia si tipul de echipament.
    private JPanel createHeader() {
        JPanel filters = new JPanel(new BorderLayout(12, 0));
        filters.setOpaque(false);
        filters.add(stations, BorderLayout.CENTER);
        filters.add(type, BorderLayout.EAST);

        JPanel header = new JPanel(new BorderLayout(0, 14));
        header.setOpaque(false);
        header.add(UiStyle.title("Simulator de alimentări"), BorderLayout.NORTH);
        header.add(filters, BorderLayout.SOUTH);
        return header;
    }

    // Returneaza cele doua liste de selectie asezate conform cerintei: pompa stanga, duza dreapta.
    private JPanel createEquipmentArea() {
        equipment.setLayout(new BoxLayout(equipment, BoxLayout.Y_AXIS));
        points.setLayout(new BoxLayout(points, BoxLayout.Y_AXIS));
        equipment.setBackground(Color.WHITE);
        points.setBackground(Color.WHITE);

        JPanel left = UiStyle.card(new BorderLayout(0, 12));
        left.add(UiStyle.muted("POMPE / STAȚII EV"), BorderLayout.NORTH);
        left.add(new JScrollPane(equipment), BorderLayout.CENTER);

        JPanel right = UiStyle.card(new BorderLayout(0, 12));
        right.add(UiStyle.muted("DUZE / CONECTORI"), BorderLayout.NORTH);
        right.add(new JScrollPane(points), BorderLayout.CENTER);

        JPanel columns = new JPanel(new GridLayout(1, 2, 16, 0));
        columns.setOpaque(false);
        columns.add(left);
        columns.add(right);
        return columns;
    }

    // Returneaza afisajul si comenzile; cresterea cantitatii apartine controllerului.
    private JPanel createDisplay() {
        JPanel values = new JPanel(new GridLayout(1, 2, 20, 0));
        values.setOpaque(false);
        quantity.setFont(new Font(Font.MONOSPACED, Font.BOLD, 32));
        total.setFont(new Font(Font.MONOSPACED, Font.BOLD, 32));
        quantity.setForeground(UiStyle.ACCENT);
        values.add(quantity);
        values.add(total);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(hold);
        actions.add(finish);
        actions.add(reset);

        JPanel information = new JPanel(new GridLayout(0, 1, 0, 10));
        information.setOpaque(false);
        information.add(detail);
        information.add(values);
        information.add(status);
        information.add(actions);

        JPanel display = UiStyle.card(new BorderLayout());
        display.add(information, BorderLayout.CENTER);
        return display;
    }

    // Traduce apasarea si eliberarea butonului in evenimente, inclusiv daca mouse-ul iese de pe el.
    private void initListeners() {
        stations.addActionListener(event -> {
            if (!updating) {
                loadEquipment(null);
            }
        });
        type.addActionListener(event -> {
            if (!updating) {
                loadEquipment(null);
            }
        });
        hold.getModel().addChangeListener(event -> {
            ButtonModel model = hold.getModel();
            onHold.accept(model.isPressed() && model.isArmed());
        });
        finish.addActionListener(event -> onFinish.run());
        reset.addActionListener(event -> onReset.run());
    }

    // Completeaza optiunile primite de la controller si pastreaza statia/punctul dupa o inregistrare.
    public void showOptions(SimulatorOptions updated) {
        Long previousStation = selectedStationId();
        Long previousPoint = selectedPoint == null ? null : selectedPoint.getId();
        options = updated;
        updating = true;
        stations.removeAllItems();

        for (SimulatorOptions.Statie station : options.getStatii()) {
            stations.addItem(new Choice<>(station, station.getDenumire()));
            if (station.getId().equals(previousStation)) {
                stations.setSelectedIndex(stations.getItemCount() - 1);
            }
        }

        updating = false;
        loadEquipment(previousPoint);
        showStatus("Alege pompa și duza, ține apăsat, apoi apasă Fin alimentare.");
    }

    // Returneaza ID-ul statiei alese pentru filtrarea locala a echipamentelor.
    @SuppressWarnings("unchecked")
    private Long selectedStationId() {
        Choice<SimulatorOptions.Statie> selected =
                (Choice<SimulatorOptions.Statie>) stations.getSelectedItem();
        return selected == null ? null : selected.getValue().getId();
    }

    // Afiseaza pompele/EV ale statiei si selecteaza punctul anterior daca mai este disponibil.
    private void loadEquipment(Long preferredPoint) {
        equipment.removeAll();
        points.removeAll();
        choices.clear();
        selectedPoint = null;

        Long stationId = selectedStationId();
        String kind = type.getSelectedIndex() == 0 ? "ALIMENTARE" : "INCARCARE_EV";
        List<SimulatorOptions.Punct> available = new ArrayList<>();

        if (options != null) {
            for (SimulatorOptions.Punct point : options.getPuncte()) {
                if (point.getStatieId().equals(stationId) && point.getTip().equals(kind)) {
                    available.add(point);
                }
            }
        }

        Long equipmentId = available.isEmpty() ? null : available.getFirst().getEchipamentId();
        for (SimulatorOptions.Punct point : available) {
            if (point.getId().equals(preferredPoint)) {
                equipmentId = point.getEchipamentId();
            }
        }

        Set<Long> added = new HashSet<>();
        for (SimulatorOptions.Punct point : available) {
            if (added.add(point.getEchipamentId())) {
                String label = (type.getSelectedIndex() == 0 ? "Pompă " : "Stație EV ") + point.getNumarEchipament();
                JButton button = choice(label);
                button.putClientProperty("id", point.getEchipamentId());
                button.addActionListener(event -> loadPoints(available, point.getEchipamentId(), null));
                equipment.add(button);
                equipment.add(Box.createVerticalStrut(8));
            }
        }

        loadPoints(available, equipmentId, preferredPoint);
        equipment.revalidate();
        equipment.repaint();
    }

    // Afiseaza duzele/conectorii echipamentului selectat si transmite punctul curent controllerului.
    private void loadPoints(List<SimulatorOptions.Punct> available, Long equipmentId, Long preferredPoint) {
        for (Component component : points.getComponents()) {
            if (component instanceof JButton button) {
                choices.remove(button);
            }
        }
        points.removeAll();
        selectedPoint = null;

        for (SimulatorOptions.Punct point : available) {
            if (point.getEchipamentId().equals(equipmentId)) {
                JButton button = choice((type.getSelectedIndex() == 0 ? "Duză " : "Conector ")
                        + point.getNumar() + " • " + point.getProdus());
                button.putClientProperty("id", point.getId());
                button.addActionListener(event -> selectPoint(point));
                points.add(button);
                points.add(Box.createVerticalStrut(8));

                if (selectedPoint == null || point.getId().equals(preferredPoint)) {
                    selectedPoint = point;
                }
            }
        }

        selectPoint(selectedPoint);
        points.revalidate();
        points.repaint();
    }

    // Returneaza un buton de selectie; controllerul poate bloca toate optiunile pe durata alimentarii.
    private JButton choice(String label) {
        JButton button = UiStyle.button(label, false);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        choices.add(button);
        return button;
    }

    // Afiseaza sursa si tariful selectat si anunta controllerul despre schimbare.
    private void selectPoint(SimulatorOptions.Punct point) {
        selectedPoint = point;
        detail.setText(point == null
                ? "Nu sunt puncte active pentru selecția aleasă."
                : (type.getSelectedIndex() == 0 ? "Pompă " : "Stație EV ")
                + point.getNumarEchipament() + " / " + point.getNumar() + " • "
                + point.getProdus() + " • " + UiStyle.money(point.getPretUnitar()) + " / " + point.getUnitate());
        markChoice(equipment, point == null ? null : point.getEchipamentId());
        markChoice(points, point == null ? null : point.getId());
        onSelection.accept(point);
        updateButtons();
    }

    // Evidentiaza butonul ales fara alta clasa de rand sau un renderer personalizat.
    private void markChoice(JPanel group, Long id) {
        for (Component component : group.getComponents()) {
            if (component instanceof JButton button) {
                button.setBackground(java.util.Objects.equals(button.getClientProperty("id"), id)
                        ? UiStyle.SELECTED : Color.WHITE);
            }
        }
    }

    // Primeste cantitatea simulata si pretul total calculat de controller pentru afisare.
    public void showValues(BigDecimal amount, String unit, BigDecimal value) {
        quantity.setText(amount.toPlainString() + " " + unit);
        total.setText(UiStyle.money(value));
    }

    // Blocheaza alegerea altui punct cat timp exista cantitate nesalvata.
    public void setPending(boolean value) {
        pending = value;
        updateButtons();
    }

    // TaskRunner blocheaza butoanele in timpul incarcarii sau inregistrarii.
    public void setBusy(boolean value) {
        busy = value;
        updateButtons();
    }

    // Actualizeaza numai comenzile, fara sa refaca afisajul la fiecare pas al timerului.
    private void updateButtons() {
        stations.setEnabled(!busy && !pending);
        type.setEnabled(!busy && !pending);
        for (JButton button : choices) {
            button.setEnabled(!busy && !pending);
        }
        boolean hasStock = selectedPoint != null && (selectedPoint.getDisponibil() == null
                || selectedPoint.getDisponibil().signum() > 0);
        hold.setEnabled(!busy && hasStock);
        finish.setEnabled(!busy && pending);
        reset.setEnabled(!busy && pending);
    }

    // Afiseaza starea simulatorului sau rezultatul inregistrarii.
    public void showStatus(String text) {
        status.setText(text);
        status.setToolTipText(text);
    }

    // Primeste schimbarea punctului de la interfata catre controller.
    public void onSelection(Consumer<SimulatorOptions.Punct> callback) {
        onSelection = callback;
    }

    // Primeste actiunea pentru butonul tinut apasat.
    public void onHold(Consumer<Boolean> callback) {
        onHold = callback;
    }

    // Primeste actiunea de finalizare a alimentarii.
    public void onFinish(Runnable callback) {
        onFinish = callback;
    }

    // Primeste actiunea de abandonare a cantitatii nesalvate.
    public void onReset(Runnable callback) {
        onReset = callback;
    }

    // Opreste controllerul atunci cand utilizatorul inchide numai fereastra auxiliara.
    public void onClose(Runnable callback) {
        addWindowListener(new WindowAdapter() {
            // Swing anunta inchiderea; controllerul opreste timerul si ignora cererile intarziate.
            @Override
            public void windowClosed(WindowEvent event) {
                callback.run();
            }
        });
    }
}
