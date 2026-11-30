package ro.fuelflow.client.ui.panels;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

public final class LoginPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color VERDE = new Color(15, 118, 110);
    private static final Color FUNDAL = new Color(240, 244, 246);
    private static final Color TEXT = new Color(23, 42, 49);

    private final JTextField utilizatorField;
    private final JPasswordField parolaField;
    private final JLabel mesajLabel;
    private final JButton loginButton;

    public LoginPanel() {
        utilizatorField = new JTextField();
        parolaField = new JPasswordField();
        mesajLabel = new JLabel(" ");
        loginButton = new JButton("Login");

        setLayout(new GridBagLayout());
        setBackground(FUNDAL);

        add(createForm(), new GridBagConstraints());
    }

    private JPanel createForm() {

        JPanel panou = new JPanel(new GridBagLayout());

        panou.setBackground(Color.WHITE);
        panou.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(210, 220, 224)),
                BorderFactory.createEmptyBorder(32, 36, 24, 36)
        ));

        GridBagConstraints pozitie = new GridBagConstraints();

        pozitie.gridx = 0;
        pozitie.weightx = 1;
        pozitie.fill = GridBagConstraints.HORIZONTAL;
        pozitie.anchor = GridBagConstraints.WEST;

        // Logo

        JLabel logo = new JLabel(
                "FuelFlow",
                new ImageIcon(creeazaIconita()),
                SwingConstants.LEFT
        );

        logo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        logo.setForeground(TEXT);
        logo.setIconTextGap(12);

        pozitie.gridy = 0;
        pozitie.insets = new Insets(0, 0, 28, 0);

        panou.add(logo, pozitie);

        // Titlu

        JLabel titlu = new JLabel("Autentificare");

        titlu.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titlu.setForeground(TEXT);

        pozitie.gridy = 1;
        pozitie.insets = new Insets(0, 0, 6, 0);

        panou.add(titlu, pozitie);

        // Descriere

        JLabel descriere = new JLabel(
                "Conectează-te cu contul de angajat."
        );

        descriere.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descriere.setForeground(new Color(100, 116, 125));

        pozitie.gridy = 2;
        pozitie.insets = new Insets(0, 0, 24, 0);

        panou.add(descriere, pozitie);

        // Utilizator label

        JLabel utilizatorLabel = new JLabel("Utilizator");

        utilizatorLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 13));
        utilizatorLabel.setLabelFor(utilizatorField);

        pozitie.gridy = 3;
        pozitie.insets = new Insets(0, 0, 6, 0);

        panou.add(utilizatorLabel, pozitie);

        // Utilizator field

        configureField(utilizatorField);

        pozitie.gridy = 4;
        pozitie.insets = new Insets(0, 0, 16, 0);

        panou.add(utilizatorField, pozitie);

        // Parola label

        JLabel parolaLabel = new JLabel("Parolă");

        parolaLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 13));
        parolaLabel.setLabelFor(parolaField);

        pozitie.gridy = 5;
        pozitie.insets = new Insets(0, 0, 6, 0);

        panou.add(parolaLabel, pozitie);

        // Parola field

        configureField(parolaField);

        pozitie.gridy = 6;
        pozitie.insets = new Insets(0, 0, 10, 0);

        panou.add(parolaField, pozitie);

        // Afisare parola

        JCheckBox afiseazaParola =
                new JCheckBox("Afișează parola");

        afiseazaParola.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));
        afiseazaParola.setOpaque(false);

        char caracterMascare = parolaField.getEchoChar();

        afiseazaParola.addActionListener(e ->
                parolaField.setEchoChar(
                        afiseazaParola.isSelected()
                                ? '\0'
                                : caracterMascare
                )
        );

        pozitie.gridy = 7;
        pozitie.insets = new Insets(0, 0, 20, 0);

        panou.add(afiseazaParola, pozitie);

        // Login button

        loginButton.setFont(
                new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(VERDE);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.setBorder(
                BorderFactory.createEmptyBorder(12, 16, 12, 16));

        pozitie.gridy = 8;
        pozitie.insets = new Insets(0, 0, 12, 0);

        panou.add(loginButton, pozitie);

        utilizatorField.addActionListener(e -> loginButton.doClick());
        parolaField.addActionListener(e -> loginButton.doClick());

        // Mesaj

        mesajLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));
        mesajLabel.setForeground(new Color(180, 45, 45));
        mesajLabel.setPreferredSize(new Dimension(320, 36));
        mesajLabel.setVerticalAlignment(SwingConstants.TOP);

        pozitie.gridy = 9;
        pozitie.insets = new Insets(0, 0, 0, 0);

        panou.add(mesajLabel, pozitie);

        return panou;
    }

    private void configureField(JTextField field) {

        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(320, 42));

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(210, 220, 224)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    private BufferedImage creeazaIconita() {

        BufferedImage iconita = new BufferedImage(
                48, 48, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D desen = iconita.createGraphics();

        desen.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        desen.setColor(VERDE);
        desen.fillRoundRect(0, 0, 48, 48, 14, 14);

        desen.setColor(Color.WHITE);
        desen.fillRoundRect(10, 10, 20, 29, 4, 4);

        desen.setColor(VERDE);
        desen.fillRoundRect(14, 14, 12, 9, 2, 2);

        desen.setColor(Color.WHITE);

        desen.setStroke(new BasicStroke(
                3,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        desen.drawLine(8, 39, 32, 39);
        desen.drawRoundRect(30, 23, 8, 13, 6, 6);
        desen.drawLine(38, 27, 38, 18);
        desen.drawLine(34, 14, 39, 19);

        desen.dispose();

        return iconita;
    }

    public String getUsername() {
        return utilizatorField.getText();
    }

    public char[] getPassword() {
        return parolaField.getPassword();
    }

    public void addLoginListener(ActionListener listener) {
        loginButton.addActionListener(listener);
    }

    public void showMessage(String message) {
        String escaped = message.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        mesajLabel.setText("<html>" + escaped + "</html>");
    }

    public void clearPassword() {
        parolaField.setText("");
    }

    public void setLoginEnabled(boolean enabled) {
        loginButton.setEnabled(enabled);
    }

    public void focusUsername() {
        utilizatorField.requestFocusInWindow();
    }

    public void focusPassword() {
        parolaField.requestFocusInWindow();
    }
}
