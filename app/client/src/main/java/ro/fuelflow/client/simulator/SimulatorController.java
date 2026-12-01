package ro.fuelflow.client.simulator;

import ro.fuelflow.client.simulator.dto.SimulatorOptions;
import ro.fuelflow.client.simulator.dto.SimulatorRequest;
import ro.fuelflow.client.tasks.TaskRunner;

import javax.swing.Timer;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

// Creste cantitatea cat timp butonul este apasat si trimite un singur POST la final.
public class SimulatorController {

    private final SimulatorFrame frame;
    private final SimulatorApi api;
    private final TaskRunner tasks;
    private final Timer timer;

    private SimulatorOptions.Punct point;
    private BigDecimal quantity = new BigDecimal("0.000");
    private LocalDateTime started;
    private String lastMessage;

    // SimulatorApplication injecteaza fereastra si API-ul; simulatorul nu foloseste SessionManager.
    public SimulatorController(SimulatorFrame frame, SimulatorApi api) {
        this.frame = frame;
        this.api = api;
        tasks = new TaskRunner(null, frame::setBusy, frame::showStatus, () -> {
        });
        timer = new Timer(200, event -> tick());

        frame.onSelection(this::select);
        frame.onHold(this::hold);
        frame.onFinish(this::finish);
        frame.onReset(this::reset);
        frame.onClose(this::stop);
    }

    // Porneste citirea echipamentelor cand se deschide fereastra auxiliara.
    public void start() {
        tasks.start();
        refresh();
    }

    // Opreste simularea si invalideaza rezultatele daca fereastra s-a inchis.
    public void stop() {
        timer.stop();
        tasks.stop();
    }

    // Citeste echipamentele active fara autentificare.
    private void refresh() {
        tasks.load("Echipamente simulator", api::options, options -> {
            frame.showOptions(options);
            if (lastMessage != null) {
                frame.showStatus(lastMessage);
            }
        });
    }

    // Incepe o cantitate noua cand utilizatorul alege alt punct.
    private void select(SimulatorOptions.Punct selected) {
        timer.stop();
        point = selected;
        reset();
    }

    // Porneste/opreste numai timerul local; eliberarea butonului nu inregistreaza alimentarea.
    private void hold(boolean pressed) {
        if (pressed && point != null) {
            if (started == null) {
                started = LocalDateTime.now();
            }
            timer.start();
        } else {
            timer.stop();
        }
    }

    // Simuleaza un pas scurt si actualizeaza numai cele doua etichete numerice.
    private void tick() {
        if (point == null) {
            return;
        }

        BigDecimal step = new BigDecimal("ALIMENTARE".equals(point.getTip()) ? "0.100" : "0.010");
        quantity = quantity.add(step);

        if (point.getDisponibil() != null && quantity.compareTo(point.getDisponibil()) >= 0) {
            quantity = point.getDisponibil().setScale(3, RoundingMode.DOWN);
            timer.stop();
            frame.showStatus("Stocul afișat a fost atins. Finalizează alimentarea.");
        }

        frame.showValues(quantity, point.getUnitate(), quantity.multiply(point.getPretUnitar()));
        frame.setPending(quantity.signum() > 0);
    }

    // Trimite cantitatea finala; serverul aplica pretul inghetat si triggerul de stoc.
    private void finish() {
        if (point == null || quantity.signum() <= 0) {
            return;
        }

        timer.stop();
        SimulatorRequest request = new SimulatorRequest(
                point.getStatieId(), point.getTip(), point.getId(), started, quantity);

        tasks.run("Inregistrare simulator", () -> api.finish(request), sale -> {
            reset();
            lastMessage = "Înregistrată #" + sale.getIdVanzare() + " • "
                    + sale.getCantitate() + " " + sale.getUnitate() + " • " + sale.getValoare() + " lei";
            frame.showStatus(lastMessage);
        }, () -> {
            if (quantity.signum() == 0) {
                refresh();
            }
        });
    }

    // Goleste doar cantitatea locala, fara sa stearga alimentari deja inregistrate.
    private void reset() {
        timer.stop();
        quantity = new BigDecimal("0.000");
        started = null;
        frame.showValues(quantity, point == null ? "l" : point.getUnitate(), BigDecimal.ZERO);
        frame.setPending(false);
    }
}
