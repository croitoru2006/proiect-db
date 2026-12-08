package ro.fuelflow.client.ui.dialogs;

import ro.fuelflow.client.api.dto.admin.AdminOptions;
import ro.fuelflow.client.api.dto.admin.AdminRequest;

import java.awt.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

// Confirma un pret nou; sugestia calculata ramane editabila, fara schimbarea perioadelor istorice.
public final class PretDialog {

    // Dialogul este construit la cererea controllerului de preturi.
    private PretDialog() {
    }

    // Returneaza tariful confirmat de admin sau null la renuntare.
    public static AdminRequest.Pret show(Component parent, AdminOptions options, boolean electric, Map<String, String> selected) {
        FormDialog form = new FormDialog(parent, electric ? "Preț energie electrică" : "Preț carburant");
        if (electric) {
            form.number("cost", "Cost/kWh", selected.get("cost") == null ? "1.00" : selected.get("cost"), 2);
            form.number("adaos", "Adaos %", selected.get("adaos") == null ? "0" : selected.get("adaos"), 2);
            form.number("tva", "TVA %", selected.get("tva") == null ? "19" : selected.get("tva"), 2);
        } else {
            Long id = selected.get("carburantId") == null ? null : Long.valueOf(selected.get("carburantId"));
            form.choice("carburantId", "Carburant", options.getCarburanti(), id, true);
        }
        form.number("pret", "Preț final", selected.get("pretSugerat"), 2);
        form.date("inceput", "Valabil din", null);
        if (electric) {
            Runnable calculate = () -> {
                BigDecimal cost = form.optionalNumber("cost"), margin = form.optionalNumber("adaos"), tax = form.optionalNumber("tva");
                if (cost != null && margin != null && tax != null) {
                    form.setNumber("pret", cost.multiply(BigDecimal.ONE.add(margin.movePointLeft(2))).multiply(BigDecimal.ONE.add(tax.movePointLeft(2))).setScale(2, RoundingMode.HALF_UP));
                }
            };
            form.onEdit("cost", calculate);
            form.onEdit("adaos", calculate);
            form.onEdit("tva", calculate);
            calculate.run();
        }
        if (!form.open()) {
            return null;
        }
        return new AdminRequest.Pret(electric ? "EV" : "CARBURANT", electric ? null : form.id("carburantId"),
                electric ? form.number("cost") : null, electric ? form.number("adaos") : null, electric ? form.number("tva") : null,
                form.number("pret"), form.day("inceput"));
    }
}
