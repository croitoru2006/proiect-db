package ro.fuelflow.client.ui.components;

import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;

// Selector de data in ordinea romana; toate panourile primesc LocalDate, iar JSON-ul ramane ISO.
public class DateField extends JPanel {

    private final JComboBox<Integer> day = new JComboBox<>();
    private final JComboBox<String> month = new JComboBox<>(new String[]{
            "Ianuarie", "Februarie", "Martie", "Aprilie", "Mai", "Iunie",
            "Iulie", "August", "Septembrie", "Octombrie", "Noiembrie", "Decembrie"
    });
    private final JComboBox<Integer> year = new JComboBox<>();
    private boolean updating;
    private Runnable onChange = () -> {
    };

    // Panourile creeaza acelasi selector cu zi, luna si an, initializat cu ziua curenta.
    public DateField() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 6, 0));
        setOpaque(false);
        for (int value = 1900; value <= LocalDate.now().getYear() + 10; value++) {
            year.addItem(value);
        }
        year.setEditable(true);
        day.setMaximumRowCount(12);
        month.setMaximumRowCount(12);
        year.setMaximumRowCount(12);
        add(day);
        add(month);
        add(year);
        setDate(LocalDate.now());
        day.addActionListener(event -> changed());
        month.addActionListener(event -> changed());
        year.addActionListener(event -> changed());
    }

    // Completeaza numarul corect de zile pentru luna aleasa, inclusiv in anii bisecti.
    private void changed() {
        if (updating) {
            return;
        }
        LocalDate first = UiStyle.date("1." + (month.getSelectedIndex() + 1) + "." + year.getEditor().getItem());
        if (first != null) {
            int selected = day.getSelectedItem() == null ? 1 : (Integer) day.getSelectedItem();
            fillDays(Math.min(selected, first.lengthOfMonth()), first.lengthOfMonth());
        }
        onChange.run();
    }

    // Reface numai lista zilelor, fara evenimente intermediare catre controller.
    private void fillDays(int selected, int count) {
        updating = true;
        if (day.getItemCount() != count) {
            day.removeAllItems();
            for (int value = 1; value <= count; value++) {
                day.addItem(value);
            }
        }
        day.setSelectedItem(selected);
        updating = false;
    }

    // Returneaza data selectata sau null daca anul introdus manual nu este valid.
    public LocalDate getDate() {
        return UiStyle.date(day.getSelectedItem() + "." + (month.getSelectedIndex() + 1) + "." + year.getEditor().getItem());
    }

    // Selecteaza data ceruta de panou, fara sa declanseze o citire HTTP pentru fiecare camp.
    public void setDate(LocalDate date) {
        updating = true;
        month.setSelectedIndex(date.getMonthValue() - 1);
        year.setSelectedItem(date.getYear());
        fillDays(date.getDayOfMonth(), YearMonth.from(date).lengthOfMonth());
        updating = false;
    }

    // Controllerul reciteste datele dupa schimbarea selectiei.
    public void onSubmit(Runnable callback) {
        onChange = callback;
    }

    // Actiunile explicite pot bloca selectorul; polling-ul nu il dezactiveaza.
    public void setInputEnabled(boolean enabled) {
        day.setEnabled(enabled);
        month.setEnabled(enabled);
        year.setEnabled(enabled);
    }
}
