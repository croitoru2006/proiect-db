package ro.fuelflow.client.ui.style;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.Objects;

// Stilul si formatarea comuna a interfetei; panourile il folosesc fara logica HTTP sau comerciala.
public final class UiStyle {

    public static final Color BACKGROUND = new Color(241, 245, 249);
    public static final Color TEXT = new Color(25, 45, 54);
    public static final Color MUTED = new Color(100, 116, 139);
    public static final Color GREEN = new Color(15, 118, 110);
    public static final Color LINE = new Color(216, 226, 232);
    public static final Color RED = new Color(175, 45, 45);
    public static final Color SELECTED = new Color(222, 243, 235);

    // Clasa are doar functii de prezentare comune si nu se instantiaza.
    private UiStyle() {
    }

    // ClientApplication configureaza aspectul inainte sa creeze ferestrele, prin API-ul public FlatLaf.
    public static void install() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("TitlePane.background", GREEN);
        UIManager.put("TitlePane.inactiveBackground", GREEN);
        UIManager.put("TitlePane.foreground", Color.WHITE);
        UIManager.put("TitlePane.inactiveForeground", Color.WHITE);
        UIManager.put("ToggleButton.selectedBackground", GREEN);
        UIManager.put("ToggleButton.hoverSelectedBackground", GREEN);
        UIManager.put("ToggleButton.focusedSelectedBackground", GREEN);
    }

    // Returneaza un titlu pentru antetul unui panou sau dialog.
    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 25));
        label.setForeground(TEXT);
        return label;
    }

    // Returneaza un text secundar pentru instructiuni si starea actualizarii.
    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(MUTED);
        return label;
    }

    // Returneaza un buton cu stil comun; controllerul sau panoul ii leaga actiunea.
    public static JButton button(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setBackground(primary ? GREEN : Color.WHITE);
        button.setForeground(primary ? Color.WHITE : TEXT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? GREEN : LINE),
                BorderFactory.createEmptyBorder(11, 15, 11, 15)
        ));
        return button;
    }

    // Returneaza un card alb care poate contine orice grup de componente.
    public static JPanel card(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        return panel;
    }

    // Returneaza un camp de text cu dimensiuni si margini comune formularelor.
    public static JTextField field(String text, int columns) {
        JTextField field = new JTextField(text, columns);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    // Returneaza modelul unui tabel consultabil; tipurile reale permit sortarea numerica.
    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            // JTable foloseste acest rezultat pentru a pastra celulele nemodificabile.
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            // JTable foloseste tipul valorii pentru compararea corecta a sumelor si datelor.
            @Override
            public Class<?> getColumnClass(int column) {
                return getRowCount() == 0 || getValueAt(0, column) == null
                        ? Object.class : getValueAt(0, column).getClass();
            }
        };
    }

    // Returneaza un tabel stilizat, cu afisarea unitara a sumelor si datelor.
    public static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(35);
        table.setShowVerticalLines(false);
        table.setGridColor(LINE);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(TEXT);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            // Swing cere reprezentarea unei celule; valorile din model raman numerice sau calendaristice.
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                                                           boolean selected, boolean focus, int row, int column) {

                super.getTableCellRendererComponent(source, value, selected, focus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setHorizontalAlignment(value instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setForeground(selected ? source.getSelectionForeground() : TEXT);

                String heading = source.getColumnName(column);
                if ("Bon".equals(heading) || "Livrare".equals(heading) || "Comandă".equals(heading)) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                }

                if (value instanceof BigDecimal amount) {
                    setText("Litri".equals(source.getColumnName(column))
                            ? amount.stripTrailingZeros().toPlainString() : money(amount));
                } else if (value instanceof LocalDateTime date) {
                    setText(date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")));
                } else if (value instanceof LocalDate date) {
                    setText(date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
                } else if ("anulat".equals(value)) {
                    setText("Bon anulat");
                    setForeground(RED);
                }

                return this;
            }
        };

        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(Number.class, renderer);
        table.setDefaultRenderer(BigDecimal.class, renderer);
        return table;
    }

    // Verifica datele tabelului inainte de actualizare, pentru a evita refresh-uri fara modificari.
    public static boolean sameRows(DefaultTableModel model, Object[][] rows) {
        if (model.getRowCount() != rows.length) {
            return false;
        }

        for (int row = 0; row < rows.length; row++) {
            for (int column = 0; column < rows[row].length; column++) {
                if (!Objects.equals(model.getValueAt(row, column), rows[row][column])) {
                    return false;
                }
            }
        }

        return true;
    }

    // Inlocuieste datele numai dupa ce panoul a salvat si golit selectia curenta.
    public static void fillRows(DefaultTableModel model, Object[][] rows) {
        model.setRowCount(0);
        for (Object[] row : rows) {
            model.addRow(row);
        }
    }

    // Goleste si indicii interni ai selectiei, ca sortarea sa nu refere randuri sterse la navigare.
    public static void clearSelection(JTable table) {
        table.clearSelection();
        table.getSelectionModel().setAnchorSelectionIndex(-1);
        table.getSelectionModel().setLeadSelectionIndex(-1);
    }

    // Returneaza o suma formatata pentru etichete, fara a schimba valoarea BigDecimal.
    public static String money(BigDecimal value) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.forLanguageTag("ro-RO"));
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        format.setRoundingMode(java.math.RoundingMode.HALF_UP);
        return format.format(value) + " lei";
    }

    // Returneaza numarul nenegativ din formular sau null pentru un text invalid.
    public static BigDecimal number(String text, int decimals) {
        String value = text.strip().replace(',', '.');

        if (value.length() > 20 || !value.matches("[0-9]+(\\.[0-9]{0," + decimals + "})?")) {
            return null;
        }

        return new BigDecimal(value).setScale(decimals);
    }

    // Returneaza data selectata sau null; panoul poate afisa instructiunea de completare.
    public static LocalDate date(String text) {
        try {
            DateTimeFormatter format = DateTimeFormatter.ofPattern("d.M.uuuu");
            return LocalDate.parse(text.strip(), format.withResolverStyle(ResolverStyle.STRICT));
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    // Adauga o eticheta si un camp intr-un formular cu doua coloane.
    public static void formRow(JPanel form, String label, JComponent field) {
        form.add(new JLabel(label));
        form.add(field);
    }

    // Afiseaza datele invalide din formular; nu este un handler de exceptii.
    public static void warning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Verifică datele", JOptionPane.WARNING_MESSAGE);
    }

    // Potriveste un dialog pe ecran si il centreaza fata de componenta apelanta.
    public static void place(JDialog dialog, Component parent, int width, int height) {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setSize(Math.min(width, screen.width - 50), Math.min(height, screen.height - 70));
        dialog.setLocationRelativeTo(parent);
    }

    // Pastreaza valoarea reala dintr-un combo, separat de eticheta afisata utilizatorului.
    public static class Choice<T> {

        private final T value;
        private final String label;

        // Panoul creeaza optiunea cand construieste lista pentru JComboBox.
        public Choice(T value, String label) {
            this.value = value;
            this.label = label;
        }

        // Returneaza valoarea selectata catre formular.
        public T getValue() {
            return value;
        }

        // JComboBox foloseste eticheta pentru afisare.
        @Override
        public String toString() {
            return label;
        }
    }
}
