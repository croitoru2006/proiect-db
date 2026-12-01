package ro.fuelflow.server.simulator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ro.fuelflow.server.dto.vanzari.VanzareResponse;
import ro.fuelflow.server.repositories.StatieRepository;
import ro.fuelflow.server.repositories.VanzariRepository;
import ro.fuelflow.server.simulator.dto.SimulatorOptions;
import ro.fuelflow.server.simulator.dto.SimulatorRequest;

// Inregistreaza numai alimentari finalizate; nu emite bonuri si nu modifica manual stocuri sau preturi.
@Service
public class SimulatorService {

    private static final Logger logger = LoggerFactory.getLogger(SimulatorService.class);

    private final SimulatorRepository repository;
    private final StatieRepository stations;
    private final VanzariRepository sales;

    // Spring injecteaza SQL-ul auxiliar si accesul comun necesar returnarii vanzarii create.
    public SimulatorService(SimulatorRepository repository,
                            StatieRepository stations,
                            VanzariRepository sales) {

        this.repository = repository;
        this.stations = stations;
        this.sales = sales;
    }

    // Returneaza optiunile catre controller pentru alegerea statiei, pompei si duzei.
    public SimulatorOptions options() {
        return repository.options();
    }

    // Returneaza vanzarea catre simulator; refuza un punct care nu mai este activ in statia aleasa.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public VanzareResponse finish(SimulatorRequest request) {
        if (!stations.lock(request.getStatieId())) {
            return null;
        }

        boolean available = false;

        for (SimulatorOptions.Punct point : repository.options().getPuncte()) {
            if (point.getStatieId().equals(request.getStatieId())
                    && point.getTip().equals(request.getTip())
                    && point.getId().equals(request.getPunctId())) {

                available = true;
                break;
            }
        }

        if (!available) {
            logger.warn("Simulator: punctul selectat nu mai este activ in statia {}", request.getStatieId());
            return null;
        }

        long id = repository.create(request);
        logger.info("Simulator: {} {} inregistrata in statia {}, cantitate {}",
                request.getTip(), id, request.getStatieId(), request.getCantitate());

        return sales.findOne(request.getTip(), id, request.getStatieId());
    }
}
