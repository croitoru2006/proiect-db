package ro.fuelflow.client.ui.dialogs;

import ro.fuelflow.client.api.dto.admin.AdminOptions;
import ro.fuelflow.client.api.dto.admin.AdminRequest;

import java.awt.Component;
import java.util.Map;

// Campurile de administrare si conversia lor in DTO-uri; nu contine HTTP sau reguli SQL.
public final class AdministrareForms {

    // Formularele sunt create la cerere, fara o instanta globala.
    private AdministrareForms() {
    }

    // Returneaza cererea categoriei sau null cand utilizatorul renunta.
    public static Object show(Component parent, String resource, String title, Map<String, String> row, AdminOptions options, Long station) {
        FormDialog form = new FormDialog(parent, title);
        boolean active = !"false".equals(row.get("activ"));
        switch (resource) {
            case "statii" -> {
                form.text("denumire", "Denumire", row.get("denumire"), true);
                address(form, row, true);
                form.text("telefon", "Telefon", row.get("telefon"), false);
                form.text("cui", "CUI", row.get("cui"), true);
            }
            case "furnizori" -> {
                form.text("denumire", "Denumire", row.get("denumire"), true);
                form.text("cui", "CUI", row.get("cui"), true);
                form.text("telefon", "Telefon", row.get("telefon"), false);
                form.text("email", "Email", row.get("email"), false);
                address(form, row, false);
            }
            case "angajati" -> {
                form.text("nume", "Nume", row.get("nume"), true);
                form.text("prenume", "Prenume", row.get("prenume"), true);
                form.text("cnp", "CNP", row.get("cnp"), true);
                form.values("functie", "Funcție", row.get("functie"), "casier", "manager", "admin");
                form.choice("statieId", "Stație (fără pentru admin)", options.getStatii(), id(row, "statieId", station), false);
                form.text("telefon", "Telefon", row.get("telefon"), false);
                form.text("email", "Email", row.get("email"), false);
                form.date("dataAngajare", "Data angajării", row.get("dataAngajare"));
                form.text("utilizator", "Utilizator", row.get("utilizator"), true);
                form.text("parola", row.isEmpty() ? "Parolă" : "Parolă nouă (opțional)", null, row.isEmpty());
            }
            case "carburanti" -> {
                form.text("denumire", "Denumire", row.get("denumire"), true);
                form.text("cod", "Cod", row.get("cod"), true);
                form.number("adaos", "Adaos %", row.getOrDefault("adaos", "0"), 2);
                form.number("tva", "TVA %", row.getOrDefault("tva", "19"), 2);
            }
            case "tipuri-conector" -> {
                form.text("denumire", "Denumire", row.get("denumire"), true);
                form.values("curent", "Curent", row.get("curent"), "AC", "DC");
            }
            case "pompe", "statii-ev" -> form.number("numar", "Număr", row.get("numar"), 0);
            case "duze" -> {
                form.choice("pompaId", "Pompă", options.getPompe(), id(row, "pompaId", null), true);
                form.choice("rezervorId", "Rezervor", options.getRezervoare(), id(row, "rezervorId", null), true);
                form.number("numar", "Număr duză", row.get("numar"), 0);
            }
            case "rezervoare" -> {
                form.choice("carburantId", "Carburant", options.getCarburanti(), id(row, "carburantId", null), true);
                form.number("numar", "Număr rezervor", row.get("numar"), 0);
                form.number("capacitate", "Capacitate, litri", row.get("capacitate"), 3);
                form.number("minim", "Nivel minim, litri", row.getOrDefault("minim", "0"), 3);
                if (row.isEmpty()) {
                    form.number("stocInitial", "Stoc inițial, litri", "0", 3);
                }
            }
            case "conectori" -> {
                form.choice("statieEvId", "Stație EV", options.getStatiiEv(), id(row, "statieEvId", null), true);
                form.choice("tipConectorId", "Tip conector", options.getTipuriConector(), id(row, "tipConectorId", null), true);
                form.number("numar", "Număr conector", row.get("numar"), 0);
                form.number("putere", "Putere, kW", row.get("putere"), 2);
            }
            default -> {
                return null;
            }
        }
        if (!"rezervoare".equals(resource)) {
            form.active("activ", "Activ", active);
        }
        if (!form.open()) {
            return null;
        }
        return switch (resource) {
            case "statii" ->
                    new AdminRequest.Statie(form.text("denumire"), form.text("localitate"), form.text("judet"), form.text("strada"), form.text("numar"), form.text("telefon"), form.text("cui"), form.checked("activ"));
            case "furnizori" ->
                    new AdminRequest.Furnizor(form.text("denumire"), form.text("cui"), form.text("telefon"), form.text("email"), form.text("localitate"), form.text("judet"), form.text("strada"), form.text("numar"), form.checked("activ"));
            case "angajati" ->
                    new AdminRequest.Angajat(form.id("statieId"), form.text("functie"), form.text("nume"), form.text("prenume"), form.text("cnp"), form.text("telefon"), form.text("email"), form.day("dataAngajare"), form.text("utilizator"), form.text("parola"), form.checked("activ"));
            case "carburanti" ->
                    new AdminRequest.Carburant(form.text("denumire"), form.text("cod"), form.number("adaos"), form.number("tva"), form.checked("activ"));
            case "tipuri-conector" ->
                    new AdminRequest.TipConector(form.text("denumire"), form.text("curent"), form.checked("activ"));
            case "pompe", "statii-ev" -> new AdminRequest.Numar(form.integer("numar"), form.checked("activ"));
            case "duze" ->
                    new AdminRequest.Duza(form.id("pompaId"), form.id("rezervorId"), form.integer("numar"), form.checked("activ"));
            case "rezervoare" ->
                    new AdminRequest.Rezervor(form.id("carburantId"), form.integer("numar"), form.number("capacitate"), form.number("minim"), row.isEmpty() ? form.number("stocInitial") : java.math.BigDecimal.ZERO);
            case "conectori" ->
                    new AdminRequest.Conector(form.id("statieEvId"), form.id("tipConectorId"), form.integer("numar"), form.number("putere"), form.checked("activ"));
            default -> null;
        };
    }

    // Reutilizeaza numai campurile vizuale ale adresei, nu logica diferitelor entitati.
    private static void address(FormDialog form, Map<String, String> row, boolean full) {
        form.text("localitate", "Localitate", row.get("localitate"), true);
        form.text("judet", "Județ", row.get("judet"), true);
        form.text("strada", "Stradă", row.get("strada"), full);
        form.text("numar", "Număr", row.get("numar"), full);
    }

    // Citeste ID-ul referintei existente sau valoarea implicita a statiei curente.
    private static Long id(Map<String, String> row, String key, Long fallback) {
        String value = row.get(key);
        return value == null ? fallback : Long.valueOf(value);
    }
}
