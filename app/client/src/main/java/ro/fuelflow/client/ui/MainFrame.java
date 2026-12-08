package ro.fuelflow.client.ui;

import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import java.awt.*;

// Fereastra principala afiseaza panouri; ClientApplication o creeaza pe firul Swing.
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    // Pastreaza dimensiunile existente ale aplicatiei si centrul ferestrei.
    public MainFrame() {
        setTitle("FuelFlow");
        getRootPane().putClientProperty("JRootPane.titleBarBackground", UiStyle.ACCENT);
        getRootPane().putClientProperty("JRootPane.titleBarForeground", Color.WHITE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setContentPane(contentPanel);
    }

    // Inlocuieste un panou cu acelasi nume, pentru a nu pastra sesiunile vechi in container.
    public void addPanel(String name, JPanel panel) {
        for (Component component : contentPanel.getComponents()) {
            if (name.equals(component.getName())) {
                contentPanel.remove(component);
            }
        }

        panel.setName(name);
        contentPanel.add(panel, name);
    }

    // Navigation cere afisarea unui panou deja construit.
    public void showPanel(String name) {
        cardLayout.show(contentPanel, name);
    }

    // Elimina componentele si datele sesiunii la logout.
    public void removePanel(String name) {
        for (Component component : contentPanel.getComponents()) {
            if (name.equals(component.getName())) {
                contentPanel.remove(component);
            }
        }
        contentPanel.revalidate();
        contentPanel.repaint();
    }
}
