package ro.fuelflow.client.ui.panels;

import ro.fuelflow.client.models.Session;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

// Organizeaza vizual panourile casierului; navigarea, logout-ul si simulatorul sunt legate din ClientApplication.
public class CasierPanel extends JPanel {

    private final CardLayout layout = new CardLayout();
    private final JPanel content = new JPanel(layout);
    private final JLabel station = new JLabel(" ");
    private final JLabel employee = new JLabel(" ");
    private final JLabel account = new JLabel(" ");
    private final JButton simulator = UiStyle.button("Simulator", false);
    private final JButton logout = UiStyle.button("Deconectare", false);
    private final Map<String, JToggleButton> sections = new LinkedHashMap<>();
    private Consumer<String> onSection = name -> {
    };

    // ClientApplication creeaza acest panou dupa autentificarea unui casier.
    public CasierPanel() {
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
        header.setBackground(UiStyle.GREEN);
        JLabel brand = UiStyle.title("FuelFlow");
        brand.setForeground(Color.WHITE);
        header.add(brand, BorderLayout.WEST);

        station.setFont(new Font("Segoe UI", Font.BOLD, 19));
        station.setForeground(Color.WHITE);
        employee.setFont(new Font("Segoe UI", Font.BOLD, 17));
        employee.setForeground(Color.WHITE);
        account.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        account.setForeground(new Color(215, 241, 235));

        JPanel person = new JPanel(new GridLayout(2, 1, 0, 5));
        person.setOpaque(false);
        person.add(employee);
        person.add(account);

        JPanel identity = new JPanel(new GridLayout(1, 2, 24, 0));
        identity.setOpaque(false);
        identity.add(station);
        identity.add(person);
        header.add(identity, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        for (JButton button : new JButton[]{simulator, logout}) {
            button.setBackground(UiStyle.GREEN);
            button.setForeground(Color.WHITE);
        }
        actions.add(simulator);
        actions.add(logout);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    // Returneaza meniul cu sectiunile implementate, fara panouri pentru manager sau admin.
    private JPanel createSidebar() {
        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 10));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));
        menu.setPreferredSize(new Dimension(190, 300));

        String[][] items = {
                {"vanzari", "Vânzări"},
                {"bonuri", "Bonurile mele"},
                {"incidente", "Incidente"},
                {"livrari", "Recepție"}
        };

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
        sidebar.add(menu, BorderLayout.NORTH);
        return sidebar;
    }

    // Adauga un panou creat de ClientApplication in zona centrala.
    public void addSection(String name, JPanel panel) {
        content.add(panel, name);
    }

    // Afiseaza sectiunea ceruta de Navigation si actualizeaza butonul activ.
    public void showSection(String name) {
        layout.show(content, name);

        sections.forEach((key, button) -> {
            button.setSelected(key.equals(name));
            button.setBackground(key.equals(name) ? UiStyle.GREEN : Color.WHITE);
            button.setForeground(key.equals(name) ? Color.WHITE : UiStyle.TEXT);
        });
    }

    // Afiseaza casierul si statia sesiunii, fara a folosi aceste etichete pentru autorizare.
    public void showSession(Session session) {
        station.setText(session.getStationName());
        station.setToolTipText(session.getStationName());
        employee.setText(session.getEmployeeName());
        employee.setToolTipText(session.getEmployeeName());
        account.setText(session.getUsername() + "  •  Casier");
    }

    // Primeste actiunea de navigare furnizata de ClientApplication.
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
