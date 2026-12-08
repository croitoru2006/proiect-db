package ro.fuelflow.client.ui.dialogs;

import ro.fuelflow.client.api.dto.admin.AdminOptions;
import ro.fuelflow.client.ui.components.DateField;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

// Formeaza doar campurile unui dialog; clasele formularelor decid ce DTO se construieste.
public class FormDialog extends JDialog {

    private final JPanel fields = new JPanel(new GridLayout(0, 2, 12, 12));
    private final Map<String, JComponent> inputs = new LinkedHashMap<>();
    private final Set<String> required = new HashSet<>();
    private boolean accepted;

    // Formularul domeniului creeaza dialogul si adauga numai campurile necesare.
    public FormDialog(Component parent, String title) {
        super(SwingUtilities.getWindowAncestor(parent), title, ModalityType.APPLICATION_MODAL);
        JButton cancel = UiStyle.button("Renunță", false), save = UiStyle.button("Salvează", true);
        cancel.addActionListener(event -> dispose());
        save.addActionListener(event -> confirm());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(cancel);
        actions.add(save);
        JPanel content = UiStyle.card(new BorderLayout(0, 16));
        JScrollPane scroll = new JScrollPane(fields);
        scroll.setBorder(null);
        content.add(scroll, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);
        UiStyle.place(this, parent, 700, 600);
    }

    // Adauga textul cu eticheta sa; parola nu este precompletata niciodata.
    public void text(String key, String label, String value, boolean mandatory) {
        JTextField field = "parola".equals(key) ? new JPasswordField(20) : UiStyle.field(value == null ? "" : value, 20);
        add(key, label, field, mandatory);
    }

    // Adauga o valoare zecimala cu precizie controlata inainte de construirea DTO-ului.
    public void number(String key, String label, String value, int decimals) {
        text(key, label, value, true);
        inputs.get(key).putClientProperty("decimals", decimals);
    }

    // Adauga starea logica a inregistrarii, fara un dialog separat pentru dezactivare.
    public void active(String key, String label, boolean value) {
        JCheckBox field = new JCheckBox();
        field.setSelected(value);
        add(key, label, field, false);
    }

    // Adauga un selector de referinte; valoarea nula este folosita pentru adminul fara statie.
    public void choice(String key, String label, List<AdminOptions.Optiune> values, Long selected, boolean mandatory) {
        JComboBox<UiStyle.Choice<Long>> field = new JComboBox<>();
        if (!mandatory) {
            field.addItem(new UiStyle.Choice<>(null, "—"));
        }
        for (var item : values) {
            field.addItem(new UiStyle.Choice<>(item.getId(), item.getNume()));
        }
        if (selected != null) {
            field.setSelectedIndex(-1);
            for (int index = 0; index < field.getItemCount(); index++) {
                if (selected.equals(field.getItemAt(index).getValue())) {
                    field.setSelectedIndex(index);
                }
            }
        }
        add(key, label, field, mandatory);
    }

    // Adauga o lista mica de valori fixe, precum functia sau tipul curentului.
    public void values(String key, String label, String selected, String... values) {
        JComboBox<String> field = new JComboBox<>(values);
        if (selected != null) {
            field.setSelectedItem(selected);
        }
        add(key, label, field, true);
    }

    // Adauga selectorul de data comun, fara campuri text in format american.
    public void date(String key, String label, String selected) {
        DateField field = new DateField();
        if (selected != null && !selected.isBlank()) {
            field.setDate(LocalDate.parse(selected));
        }
        add(key, label, field, true);
    }

    // Leaga componenta de eticheta si de cheia citita ulterior de formularul domeniului.
    private void add(String key, String label, JComponent component, boolean mandatory) {
        inputs.put(key, component);
        if (mandatory) {
            required.add(key);
        }
        UiStyle.formRow(fields, label, component);
    }

    // Returneaza textul completat, sau null daca un camp optional a ramas gol.
    public String text(String key) {
        JComponent field = inputs.get(key);
        String value = field instanceof JComboBox<?> combo ? String.valueOf(combo.getSelectedItem()) : ((JTextField) field).getText();
        return value.isBlank() ? null : "parola".equals(key) ? value : value.strip();
    }

    // Returneaza valoarea numerica deja validata a campului.
    public BigDecimal number(String key) {
        return UiStyle.number(text(key), (Integer) inputs.get(key).getClientProperty("decimals"));
    }

    // Un formular poate recalcula local o sugestie dupa editarea unui camp numeric.
    public void onEdit(String key, Runnable callback) {
        ((JTextField) inputs.get(key)).getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            // Text adaugat in campul numeric.
            public void insertUpdate(javax.swing.event.DocumentEvent event) {
                callback.run();
            }

            // Text eliminat din campul numeric.
            public void removeUpdate(javax.swing.event.DocumentEvent event) {
                callback.run();
            }

            // Modificare a documentului campului.
            public void changedUpdate(javax.swing.event.DocumentEvent event) {
                callback.run();
            }
        });
    }

    // Returneaza o valoare intermediara, inclusiv null in timpul completarii formularului.
    public BigDecimal optionalNumber(String key) {
        String text = ((JTextField) inputs.get(key)).getText();
        return UiStyle.number(text, (Integer) inputs.get(key).getClientProperty("decimals"));
    }

    // Completeaza pretul calculat de formular, lasandu-l editabil pentru administrator.
    public void setNumber(String key, BigDecimal value) {
        ((JTextField) inputs.get(key)).setText(value.toPlainString());
    }

    // Returneaza un numar intreg pentru numerotarea echipamentului.
    public Integer integer(String key) {
        return number(key).intValue();
    }

    // Returneaza ID-ul din selector, nu textul afisat utilizatorului.
    @SuppressWarnings("unchecked")
    public Long id(String key) {
        var value = (UiStyle.Choice<Long>) ((JComboBox<?>) inputs.get(key)).getSelectedItem();
        return value == null ? null : value.getValue();
    }

    // Returneaza starea bifei pentru activarea sau dezactivarea logica.
    public boolean checked(String key) {
        return ((JCheckBox) inputs.get(key)).isSelected();
    }

    // Returneaza data selectata in formular.
    public LocalDate day(String key) {
        return ((DateField) inputs.get(key)).getDate();
    }

    // Afiseaza formularul si returneaza daca utilizatorul l-a confirmat.
    public boolean open() {
        setVisible(true);
        return accepted;
    }

    // Verifica doar forma datelor; unicitatea, stocul si drepturile sunt reverificate de server.
    private void confirm() {
        for (var entry : inputs.entrySet()) {
            String key = entry.getKey();
            JComponent field = entry.getValue();
            if (required.contains(key) && isMissing(field)) {
                UiStyle.warning(this, "Completează toate câmpurile obligatorii.");
                return;
            }
            if (field instanceof JTextField text && field.getClientProperty("decimals") instanceof Integer decimals) {
                BigDecimal value = UiStyle.number(text.getText(), decimals);
                if (value == null || (decimals == 0 && value.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0)) {
                    UiStyle.warning(this, "Verifică valorile numerice introduse.");
                    return;
                }
            }
        }
        accepted = true;
        dispose();
    }

    private boolean isMissing(JComponent field) {
        if (field instanceof DateField date) {
            return date.getDate() == null;
        }
        if (field instanceof JComboBox<?> combo) {
            return combo.getSelectedItem() == null;
        }
        if (field instanceof JTextField text) {
            return text.getText().isBlank();
        }
        return false;
    }
}
