package ro.fuelflow.client.ui.dialogs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ro.fuelflow.client.api.dto.bonuri.BonResponse;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.*;
import java.awt.*;

// Prezinta bonul numai pentru consultare; nu contine salvare, export sau imprimare.
public final class BonDialog {

    private static final Logger logger = LoggerFactory.getLogger(BonDialog.class);

    // Fiecare apel show construieste un dialog independent.
    private BonDialog() {
    }

    // Controllerul transmite bonul serverului; anularea este afisata separat, cu rosu, sub continut.
    public static void show(Component parent, BonResponse receipt) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent),
                "Bon #" + receipt.getNumar(), Dialog.ModalityType.APPLICATION_MODAL);

        JTextArea text = new JTextArea(BonFormatter.format(receipt));
        text.setEditable(false);
        text.setBackground(Color.WHITE);
        text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        text.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        text.setCaretPosition(0);

        JButton close = UiStyle.button("Închide", false);
        close.addActionListener(event -> dialog.dispose());

        JPanel bottom = new JPanel(new BorderLayout(12, 0));
        bottom.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        bottom.setBackground(Color.WHITE);
        bottom.add(close, BorderLayout.EAST);

        if ("anulat".equals(receipt.getStare())) {
            JLabel cancelled = new JLabel("Bon anulat");
            cancelled.setForeground(UiStyle.RED);
            cancelled.setFont(new Font("Segoe UI", Font.BOLD, 17));
            bottom.add(cancelled, BorderLayout.WEST);
        }

        dialog.add(new JScrollPane(text), BorderLayout.CENTER);
        dialog.add(bottom, BorderLayout.SOUTH);
        UiStyle.place(dialog, parent, 620, 680);

        logger.info("Afisare bon {}, stare {}", receipt.getId(), receipt.getStare());
        dialog.setVisible(true);
    }
}
