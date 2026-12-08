package ro.fuelflow.client.ui.panels;

import ro.fuelflow.client.models.Session;
import ro.fuelflow.client.ui.style.UiStyle;
import ro.fuelflow.client.api.dto.admin.AdminOptions;

import java.util.List;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

// Organizeaza antetul si meniul fiecarui rol, fara reguli comerciale sau cereri HTTP.
public class StatiePanel extends JPanel {

    private final boolean manager;
    private final boolean admin;
    private final JComboBox<UiStyle.Choice<AdminOptions.Optiune>> stationSelector = new JComboBox<>();
    private boolean fillingStations;
    private Consumer<AdminOptions.Optiune> onStation = value -> {
    };

    private final CardLayout layout = new CardLayout();
    private final JPanel content = new JPanel(layout);
    private final JLabel station = new JLabel(" ");
    private final JLabel employee = new JLabel(" ");
    private final JLabel account = new JLabel(" ");
    private final JLabel message = new JLabel();
    private final JButton simulator = UiStyle.button("Simulator", false);
    private final JButton logout = UiStyle.button("Deconectare", false);
    private final Map<String, JToggleButton> sections = new LinkedHashMap<>();
    private Consumer<String> onSection = name -> {
    };

    // StatieController alege meniul dupa rolul primit la autentificare.
    public StatiePanel(String role) {
        this.manager = !"CASIER".equals(role);
        this.admin = "ADMIN".equals(role);
        setLayout(new BorderLayout());
        setBackground(UiStyle.BACKGROUND);
        add(createHeader(), BorderLayout.NORTH);
        add(createSidebar(), BorderLayout.WEST);

        content.setBackground(UiStyle.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(24, 8, 24, 24));
        add(content, BorderLayout.CENTER);
    }

    // Construieste antetul cu identitate si actiunile comune; butonul Simulator exista numai aici.
    private JPanel createHeader() {
        JPanel header = UiStyle.card(new BorderLayout(20, 0));
        JLabel brand = UiStyle.title("FuelFlow");
        brand.setForeground(UiStyle.ACCENT);
        header.add(brand, BorderLayout.WEST);

        station.setFont(new Font("Segoe UI", Font.BOLD, 19));
        station.setForeground(UiStyle.TEXT);
        employee.setFont(new Font("Segoe UI", Font.BOLD, 17));
        employee.setForeground(UiStyle.TEXT);
        account.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        account.setForeground(UiStyle.MUTED);

        JPanel person = new JPanel(new GridLayout(2, 1, 0, 5));
        person.setOpaque(false);
        person.add(employee);
        person.add(account);

        JPanel identity = new JPanel(new GridLayout(1, 2, 24, 0));
        identity.setOpaque(false);
        if (admin) {
            stationSelector.addActionListener(event -> {
                if (!fillingStations && stationSelector.getSelectedIndex() >= 0) {
                    onStation.accept(stationSelector.getItemAt(stationSelector.getSelectedIndex()).getValue());
                }
            });
            identity.add(stationSelector);
        } else {
            identity.add(station);
        }
        identity.add(person);
        header.add(identity, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(simulator);
        actions.add(logout);
        header.add(actions, BorderLayout.EAST);
        message.setForeground(UiStyle.RED);
        message.setVisible(false);
        header.add(message, BorderLayout.SOUTH);
        return header;
    }

    // Returneaza meniul rolului conectat; administratorul are si sectiunile globale ale retelei.
    private JPanel createSidebar() {
        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 10));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));

        String[][] cashierItems = {
                {"vanzari", "Vânzări"},
                {"bonuri", "Bonurile mele"},
                {"incidente", "Incidente"},
                {"livrari", "Recepție"}
        };

        String[][] managerItems = {
                {"dashboard", "Dashboard"},
                {"vanzari", "Vânzări"},
                {"bonuri", "Bonurile mele"},
                {"stocuri", "Stocuri"},
                {"comenzi", "Comenzi"},
                {"incidente", "Incidente"},
                {"livrari", "Recepție"}
        };
        String[][] adminItems = {
                {"dashboard", "Dashboard"}, {"vanzari", "Vânzări"}, {"bonuri", "Bonuri"}, {"stocuri", "Stocuri"},
                {"comenzi", "Comenzi"}, {"incidente", "Incidente"}, {"livrari", "Recepție"}, {"preturi", "Prețuri"},
                {"rapoarte", "Rapoarte"}, {"administrare", "Administrare"}
        };
        String[][] items = admin ? adminItems : manager ? managerItems : cashierItems;
        menu.setPreferredSize(new Dimension(190, items.length * 52 + (items.length - 1) * 10 + 48));

        ButtonGroup group = new ButtonGroup();

        for (String[] item : items) {
            JToggleButton button = new JToggleButton(item[1]);
            button.setFont(new Font("Segoe UI", Font.BOLD, 15));
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setFocusPainted(false);
            button.setContentAreaFilled(true);
            button.setOpaque(true);
            button.setBorder(BorderFactory.createEmptyBorder(15, 12, 15, 12));
            button.addActionListener(event -> onSection.accept(item[0]));

            group.add(button);
            menu.add(button);
            sections.put(item[0], button);
        }

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setOpaque(false);
        JScrollPane scroll = new JScrollPane(menu);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(UiStyle.BACKGROUND);
        scroll.setPreferredSize(new Dimension(190, 300));
        sidebar.add(scroll, BorderLayout.CENTER);
        return sidebar;
    }

    // Adauga un panou creat de StatieController in zona centrala.
    public void addSection(String name, JPanel panel) {
        content.add(panel, name);
    }

    // Afiseaza sectiunea ceruta de Navigation si actualizeaza butonul activ.
    public void showSection(String name) {
        layout.show(content, name);

        sections.forEach((key, button) -> {
            button.setSelected(key.equals(name));
            button.setBackground(key.equals(name) ? UiStyle.ACCENT : Color.WHITE);
            button.setForeground(key.equals(name) ? Color.WHITE : UiStyle.TEXT);
        });
    }

    // Afiseaza casierul si statia sesiunii, fara a folosi aceste etichete pentru autorizare.
    public void showSession(Session session) {
        station.setText(session.getStationName());
        station.setToolTipText(session.getStationName());
        employee.setText(session.getEmployeeName());
        employee.setToolTipText(session.getEmployeeName());
        account.setText(session.getUsername() + "  •  " + (admin ? "Administrator" : manager ? "Manager" : "Casier"));
        if (admin) {
            sections.forEach((key, button) -> button.setEnabled(session.getStationId() != null || java.util.Set.of("dashboard", "rapoarte", "administrare").contains(key)));
        }
    }

    // Completeaza statii reale, fara sa declanseze schimbari intermediare de sesiune.
    public void showStations(List<AdminOptions.Optiune> stations, Long selected) {
        fillingStations = true;
        stationSelector.removeAllItems();
        stationSelector.addItem(new UiStyle.Choice<>(null, "Toată rețeaua"));
        for (var item : stations) {
            stationSelector.addItem(new UiStyle.Choice<>(item, item.getNume()));
        }
        for (int index = 1; index < stationSelector.getItemCount(); index++) {
            if (stationSelector.getItemAt(index).getValue().getId().equals(selected)) {
                stationSelector.setSelectedIndex(index);
            }
        }
        fillingStations = false;
    }

    // StatieController reconstruieste zona de lucru la schimbarea statiei, pastrand acelasi utilizator.
    public void onStation(Consumer<AdminOptions.Optiune> callback) {
        onStation = callback;
    }

    // Afiseaza numai o problema de incarcare a selectorului, fara mesaje permanente de refresh.
    public void showMessage(String text) {
        message.setText(text);
        message.setVisible(!text.isBlank());
    }

    // Primeste actiunea de navigare furnizata de StatieController.
    public void onSection(Consumer<String> callback) {
        onSection = callback;
    }

    // Leaga logout-ul fara ca panoul sa cunoasca SessionManager.
    public void onLogout(Runnable callback) {
        logout.addActionListener(event -> callback.run());
    }

    // Leaga deschiderea simulatorului fara logica auxiliara in acest panou.
    public void onSimulator(Runnable callback) {
        simulator.addActionListener(event -> callback.run());
    }
}
