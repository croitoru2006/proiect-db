package ro.fuelflow.client.ui.panels;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {

    public DashboardPanel() {
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);

        JLabel welcomeLabel = new JLabel("WELCOME");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 60));
        welcomeLabel.setForeground(new Color(15, 118, 110));

        add(welcomeLabel);
    }
}