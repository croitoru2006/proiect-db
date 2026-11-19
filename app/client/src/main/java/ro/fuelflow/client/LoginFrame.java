package ro.fuelflow.client;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Arrays;

public final class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final Color VERDE = new Color(15, 118, 110);

    private final JTextField utilizatorField = new JTextField();
    private final JPasswordField parolaField = new JPasswordField();
    private final JLabel mesajLabel = new JLabel(" ");

    public LoginFrame() {
        super("FuelFlow | Autentificare");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        BufferedImage iconita = creeazaIconita();
        setIconImage(iconita);

        JPanel panou = new JPanel(new GridBagLayout());
        panou.setBackground(Color.WHITE);
        panou.setBorder(BorderFactory.createEmptyBorder(32, 36, 24, 36));
        setContentPane(panou);

        GridBagConstraints pozitie = new GridBagConstraints();
        pozitie.gridx = 0;
        pozitie.weightx = 1;
        pozitie.fill = GridBagConstraints.HORIZONTAL;
        pozitie.anchor = GridBagConstraints.WEST;

        JLabel logo = new JLabel("FuelFlow", new ImageIcon(iconita), SwingConstants.LEFT);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        logo.setForeground(new Color(23, 42, 49));
        logo.setIconTextGap(12);
        pozitie.gridy = 0;
        pozitie.insets = new Insets(0, 0, 28, 0);
        panou.add(logo, pozitie);

        JLabel titlu = new JLabel("Autentificare");
        titlu.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titlu.setForeground(new Color(23, 42, 49));
        pozitie.gridy = 1;
        pozitie.insets = new Insets(0, 0, 6, 0);
        panou.add(titlu, pozitie);

        JLabel descriere = new JLabel("Conectează-te cu contul de angajat.");
        descriere.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descriere.setForeground(new Color(100, 116, 125));
        pozitie.gridy = 2;
        pozitie.insets = new Insets(0, 0, 24, 0);
        panou.add(descriere, pozitie);

        JLabel utilizatorLabel = new JLabel("Utilizator");
        utilizatorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        utilizatorLabel.setLabelFor(utilizatorField);
        pozitie.gridy = 3;
        pozitie.insets = new Insets(0, 0, 6, 0);
        panou.add(utilizatorLabel, pozitie);

        utilizatorField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        utilizatorField.setPreferredSize(new Dimension(320, 42));
        utilizatorField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 220, 224)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        pozitie.gridy = 4;
        pozitie.insets = new Insets(0, 0, 16, 0);
        panou.add(utilizatorField, pozitie);

        JLabel parolaLabel = new JLabel("Parolă");
        parolaLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        parolaLabel.setLabelFor(parolaField);
        pozitie.gridy = 5;
        pozitie.insets = new Insets(0, 0, 6, 0);
        panou.add(parolaLabel, pozitie);

        parolaField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        parolaField.setPreferredSize(new Dimension(320, 42));
        parolaField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 220, 224)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        pozitie.gridy = 6;
        pozitie.insets = new Insets(0, 0, 10, 0);
        panou.add(parolaField, pozitie);

        JCheckBox afiseazaParola = new JCheckBox("Afișează parola");
        afiseazaParola.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        afiseazaParola.setOpaque(false);
        char caracterMascare = parolaField.getEchoChar();
        afiseazaParola.addActionListener(e ->
                parolaField.setEchoChar(afiseazaParola.isSelected() ? '\0' : caracterMascare));
        pozitie.gridy = 7;
        pozitie.insets = new Insets(0, 0, 20, 0);
        panou.add(afiseazaParola, pozitie);

        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(VERDE);
        loginButton.setForeground(Color.WHITE);
        loginButton.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        loginButton.addActionListener(e -> login());
        pozitie.gridy = 8;
        pozitie.insets = new Insets(0, 0, 12, 0);
        panou.add(loginButton, pozitie);
        getRootPane().setDefaultButton(loginButton);

        mesajLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        mesajLabel.setForeground(new Color(180, 45, 45));
        pozitie.gridy = 9;
        pozitie.insets = new Insets(0, 0, 0, 0);
        panou.add(mesajLabel, pozitie);

        pack();
        setLocationRelativeTo(null);
    }

    private void login() {
        if (utilizatorField.getText().isBlank()) {
            mesajLabel.setText("Introdu numele de utilizator.");
            utilizatorField.requestFocusInWindow();
            return;
        }

        char[] parola = parolaField.getPassword();
        boolean parolaGoala = parola.length == 0;
        Arrays.fill(parola, '\0');

        if (parolaGoala) {
            mesajLabel.setText("Introdu parola.");
            parolaField.requestFocusInWindow();
            return;
        }

        // Autentificarea prin ApiClient.login va fi adăugată aici.
        mesajLabel.setText("Conectarea nu este disponibilă momentan.");
    }

    private BufferedImage creeazaIconita() {
        BufferedImage iconita = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D desen = iconita.createGraphics();
        desen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        desen.setColor(VERDE);
        desen.fillRoundRect(0, 0, 48, 48, 14, 14);
        desen.setColor(Color.WHITE);
        desen.fillRoundRect(10, 10, 20, 29, 4, 4);
        desen.setColor(VERDE);
        desen.fillRoundRect(14, 14, 12, 9, 2, 2);

        desen.setColor(Color.WHITE);
        desen.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        desen.drawLine(8, 39, 32, 39);
        desen.drawRoundRect(30, 23, 8, 13, 6, 6);
        desen.drawLine(38, 27, 38, 18);
        desen.drawLine(34, 14, 39, 19);
        desen.dispose();
        return iconita;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
