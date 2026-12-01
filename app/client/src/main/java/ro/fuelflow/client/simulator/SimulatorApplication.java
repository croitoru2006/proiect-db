package ro.fuelflow.client.simulator;

import ro.fuelflow.client.api.ApiClient;
import ro.fuelflow.client.ui.style.UiStyle;

import javax.swing.SwingUtilities;

// Punct separat de pornire; acelasi open este folosit de butonul din panoul casierului.
public final class SimulatorApplication {

    // Clasa doar construieste componentele auxiliare si nu se instantiaza.
    private SimulatorApplication() {
    }

    // Permite rularea simulatorului separat din IDE sau din acelasi JAR al clientului.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UiStyle.install();
            open();
        });
    }

    // Creeaza si leaga manual fereastra, API-ul si controllerul, apoi returneaza fereastra apelantului.
    public static SimulatorFrame open() {
        SimulatorFrame frame = new SimulatorFrame();
        SimulatorApi api = new SimulatorApi(new ApiClient());
        SimulatorController controller = new SimulatorController(frame, api);
        controller.start();
        frame.setVisible(true);
        return frame;
    }
}
