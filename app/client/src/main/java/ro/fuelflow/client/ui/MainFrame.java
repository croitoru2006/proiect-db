package ro.fuelflow.client.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    public MainFrame() {

        setTitle("FuelFlow");
        setSize(1200, 800);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setContentPane(contentPanel);
    }

    public void addPanel(String name, JPanel panel) {
        contentPanel.add(panel, name);
    }

    public void showPanel(String name) {
        cardLayout.show(contentPanel, name);
    }
}
