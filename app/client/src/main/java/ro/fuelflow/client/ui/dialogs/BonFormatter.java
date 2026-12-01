package ro.fuelflow.client.ui.dialogs;

import ro.fuelflow.client.api.dto.bonuri.BonResponse;
import ro.fuelflow.client.ui.style.UiStyle;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

// Creeaza textul bonului pentru acelasi continut in previzualizare, fisier si imprimare.
public final class BonFormatter {

    private static final String LINE = "------------------------------------------------\n";

    // Formatarea este comuna tuturor bonurilor si nu necesita o instanta.
    private BonFormatter() {
    }

    // Returneaza textul complet catre BonDialog, folosind numai valorile confirmate de server.
    public static String format(BonResponse receipt) {
        StringBuilder text = new StringBuilder();
        text.append(receipt.getStatie()).append("\nCUI: ").append(receipt.getCui()).append("\n");
        text.append(receipt.getAdresa()).append("\n").append(LINE);
        text.append("BON DIGITAL NR. ").append(receipt.getNumar());
        text.append("\n");
        text.append(receipt.getDataOra().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")));
        text.append("\nCasier: ").append(receipt.getCasier()).append("\n").append(LINE);

        BigDecimal base = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;

        for (BonResponse.Linie item : receipt.getLinii()) {
            text.append(item.getProdus()).append("\n");
            boolean ev = "INCARCARE_EV".equals(item.getTip());
            String equipment = ev ? "Statie EV " : "Pompa ";
            String point = ev ? " / Conector " : " / Duza ";
            text.append(equipment).append(item.getNumarEchipament());
            text.append(point).append(item.getNumarDuza());
            text.append("\n  ").append(item.getCantitate()).append(" ").append(item.getUnitate());
            text.append(" x ").append(item.getPretUnitar()).append(" = ").append(UiStyle.money(item.getValoare()));
            text.append("\n");
            base = base.add(item.getBaza());
            tax = tax.add(item.getTva());
        }

        if (!receipt.getLinii().isEmpty()) {
            text.append("\nBaza impozabila: ").append(UiStyle.money(base));
            text.append("\nTVA: ").append(UiStyle.money(tax)).append("\n");
        }

        text.append(LINE).append("TOTAL: ").append(UiStyle.money(receipt.getTotal()));
        text.append("\nNumerar: ").append(UiStyle.money(receipt.getNumerar()));
        text.append("\nCard: ").append(UiStyle.money(receipt.getCard())).append("\n");

        return text.toString();
    }
}
