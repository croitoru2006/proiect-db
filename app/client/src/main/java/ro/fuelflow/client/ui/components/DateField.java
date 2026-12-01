package ro.fuelflow.client.ui.components;

import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

// Data in ordinea romana: zi, luna, an; panourile primesc LocalDate, iar API-ul pastreaza JSON-ul ISO.
public class DateField extends JPanel {

    private final JTextField day = UiStyle.field("", 2);
    private final JTextField month = UiStyle.field("", 2);
    private final JTextField year = UiStyle.field("", 4);

    // Panourile de bonuri, receptii si formularul de livrare creeaza acelasi editor simplu.
    public DateField() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
        setOpaque(false);
        addPart("Zi", day);
        addPart("Lună", month);
        addPart("An", year);
        setDate(LocalDate.now());
    }

    // Leaga eticheta de camp si pastreaza ordinea naturala de completare cu Tab.
    private void addPart(String label, JTextField field) {
        JLabel caption = new JLabel(label);
        caption.setLabelFor(field);
        field.setHorizontalAlignment(SwingConstants.CENTER);
        add(caption);
        add(field);
    }

    // Returneaza data catre controller sau null pentru o zi imposibila ori campuri incomplete.
    public LocalDate getDate() {
        return UiStyle.date(day.getText().strip() + "." + month.getText().strip() + "." + year.getText().strip());
    }

    // Panoul completeaza data curenta sau ziua receptiei tocmai inregistrate.
    public void setDate(LocalDate date) {
        day.setText(String.format("%02d", date.getDayOfMonth()));
        month.setText(String.format("%02d", date.getMonthValue()));
        year.setText(Integer.toString(date.getYear()));
    }

    // Enter in oricare camp cere controllerului sa reincarce ziua aleasa.
    public void onSubmit(Runnable callback) {
        day.addActionListener(event -> callback.run());
        month.addActionListener(event -> callback.run());
        year.addActionListener(event -> callback.run());
    }

    // TaskRunner dezactiveaza cele trei campuri pe durata unei cereri.
    public void setInputEnabled(boolean enabled) {
        day.setEnabled(enabled);
        month.setEnabled(enabled);
        year.setEnabled(enabled);
    }
}
