package ro.fuelflow.server.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ro.fuelflow.server.dto.comenzi.ComandaOptions;
import ro.fuelflow.server.dto.comenzi.ComandaRequest;
import ro.fuelflow.server.dto.comenzi.ComandaResponse;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.repositories.ComenziRepository;
import ro.fuelflow.server.repositories.StatieRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Regulile comenzilor managerului; prima receptie blocheaza editarea si anularea.
@Service
public class ComenziService {

    private static final Logger logger = LoggerFactory.getLogger(ComenziService.class);
    private final ComenziRepository orders;
    private final StatieRepository stations;

    // Spring injecteaza SQL-ul comenzilor si blocarea comuna folosita si de receptii.
    public ComenziService(ComenziRepository orders, StatieRepository stations) {
        this.orders = orders;
        this.stations = stations;
    }

    // Returneaza controllerului un istoric consistent al statiei, cu linii si progres.
    @Transactional(readOnly = true)
    public List<ComandaResponse> list(long stationId) {
        logger.debug("Citire Q07: comenzi si linii pentru statia {}", stationId);
        return orders.list(stationId);
    }

    // Returneaza optiunile de aprovizionare pentru formularul managerului.
    public ComandaOptions options(long stationId) {
        return orders.options(stationId);
    }

    // Creeaza antetul si toate liniile impreuna; un refuz normal apare inainte de prima scriere.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public List<ComandaResponse> create(Angajat employee, ComandaRequest request) {
        if (!stations.lock(employee.getIdStatie()) || !valid(request, employee.getIdStatie())) {
            return null;
        }
        long id = orders.create(employee.getIdStatie(), employee.getIdAngajat(), request.getFurnizorId());
        for (ComandaRequest.Linie line : request.getLinii()) {
            orders.addLine(id, line);
        }
        logger.info("Comanda {} plasata de manager {}, statie {}, {} linii", id,
                employee.getIdAngajat(), employee.getIdStatie(), request.getLinii().size());
        return orders.list(employee.getIdStatie());
    }

    // Modifica numai o comanda plasata fara receptii, pastrand data si autorul initial.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public List<ComandaResponse> update(Angajat employee, long id, ComandaRequest request) {
        if (!stations.lock(employee.getIdStatie()) || !orders.lockEditable(id, employee.getIdStatie())
                || !valid(request, employee.getIdStatie())) {
            logger.warn("Editare comanda {} refuzata: statie, date sau receptie existenta", id);
            return null;
        }
        orders.replace(id, request.getFurnizorId());
        for (ComandaRequest.Linie line : request.getLinii()) {
            orders.addLine(id, line);
        }
        logger.info("Comanda {} modificata de manager {}, statie {}", id, employee.getIdAngajat(), employee.getIdStatie());
        return orders.list(employee.getIdStatie());
    }

    // Anuleaza numai inaintea primei receptii, inclusiv cand alt operator receptioneaza simultan.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public List<ComandaResponse> cancel(Angajat employee, long id) {
        if (!stations.lock(employee.getIdStatie()) || !orders.lockEditable(id, employee.getIdStatie())) {
            logger.warn("Anulare comanda {} refuzata: comanda nu mai poate fi anulata in aceasta statie", id);
            return null;
        }
        orders.cancel(id, employee.getIdStatie());
        logger.info("Comanda {} anulata de manager {}, statie {}", id, employee.getIdAngajat(), employee.getIdStatie());
        return orders.list(employee.getIdStatie());
    }

    // Verifica furnizorul, carburantii proprii si lipsa liniilor duplicate; cantitatile sunt validate de Spring.
    private boolean valid(ComandaRequest request, long stationId) {
        ComandaOptions options = orders.options(stationId);
        if (!contains(options.getFurnizori(), request.getFurnizorId())) {
            logger.warn("Comanda refuzata: furnizor inactiv");
            return false;
        }
        Set<Long> added = new HashSet<>();
        for (ComandaRequest.Linie line : request.getLinii()) {
            if (!contains(options.getCarburanti(), line.getCarburantId())) {
                logger.warn("Comanda refuzata: carburant indisponibil");
                return false;
            }
            if (added.contains(line.getCarburantId())) {
                logger.warn("Comanda refuzata: linie duplicata");
                return false;
            }
            added.add(line.getCarburantId());
        }
        return true;
    }

    private boolean contains(List<ComandaOptions.Optiune> options, Long id) {
        for (ComandaOptions.Optiune option : options) {
            if (option.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }
}
