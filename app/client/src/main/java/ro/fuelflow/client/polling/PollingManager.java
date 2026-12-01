package ro.fuelflow.client.polling;

import javax.swing.Timer;

// Declanseaza citirea periodica; HTTP-ul este executat separat de TaskRunner.
public class PollingManager {

    private final Timer timer;

    // Controllerul creeaza timerul cu intervalul si metoda lui de actualizare.
    public PollingManager(int intervalMillis, Runnable task) {
        timer = new Timer(intervalMillis, event -> task.run());
        timer.setInitialDelay(0);
    }

    // Porneste si prima citire imediata cand utilizatorul intra in panou.
    public void start() {
        if (!timer.isRunning()) {
            timer.start();
        }
    }

    // Opreste declansarile la navigare, logout sau deschiderea unui formular.
    public void stop() {
        timer.stop();
    }
}
