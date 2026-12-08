package ro.fuelflow.server.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ro.fuelflow.server.dto.admin.AdminRequest;
import ro.fuelflow.server.dto.admin.TabelResponse;
import ro.fuelflow.server.repositories.EchipamenteRepository;
import ro.fuelflow.server.repositories.StatieRepository;

import java.math.BigDecimal;
import java.util.Map;

// Integritatea echipamentelor: aceeasi statie, numere unice, stoc corect si pastrarea istoricului.
@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class EchipamenteService {

    private static final Logger logger = LoggerFactory.getLogger(EchipamenteService.class);
    private final EchipamenteRepository equipment;
    private final StatieRepository stations;

    // Spring injecteaza SQL-ul echipamentelor si blocarea folosita si de simulator si receptii.
    public EchipamenteService(EchipamenteRepository equipment, StatieRepository stations) {
        this.equipment = equipment;
        this.stations = stations;
    }

    @Transactional(readOnly = true)
    public TabelResponse tanks(long stationId) {
        return equipment.tanks(stationId);
    }

    @Transactional(readOnly = true)
    public TabelResponse pumps(long stationId) {
        return equipment.pumps(stationId);
    }

    @Transactional(readOnly = true)
    public TabelResponse nozzles(long stationId) {
        return equipment.nozzles(stationId);
    }

    @Transactional(readOnly = true)
    public TabelResponse chargers(long stationId) {
        return equipment.chargers(stationId);
    }

    @Transactional(readOnly = true)
    public TabelResponse connectors(long stationId) {
        return equipment.connectors(stationId);
    }

    // Creeaza sau editeaza o pompa ori o statie EV din statia selectata.
    public String number(long stationId, long id, AdminRequest.Numar request, boolean electric) {
        if (!stations.lock(stationId)) {
            return "Stația trebuie să fie activă.";
        }
        String type = electric ? "statii-ev" : "pompe";
        Map<String, Object> old = id == 0 ? null : equipment.find(type, id, stationId);
        if (id != 0 && old == null) {
            return "Echipamentul nu aparține stației selectate.";
        }
        if (equipment.duplicate(type, stationId, request.getNumar(), id)) {
            return "Numărul este deja folosit în această stație.";
        }
        if (old != null && number(old, "numar") != request.getNumar() && equipment.parentHistory(id, electric)) {
            return "Echipamentul cu vânzări în istoric nu poate fi renumerotat.";
        }
        if (electric && id != 0 && !request.isActiv() && equipment.charging(id, true)) {
            return "Există o încărcare în desfășurare.";
        }
        equipment.saveNumber(stationId, id, request, electric);
        logger.info("{} {} salvat in statia {}", type, id, stationId);
        return null;
    }

    // Rezervorul nu are dezactivare in schema; schimbarea carburantului cere un rezervor gol.
    public String tank(long stationId, long id, AdminRequest.Rezervor request) {
        if (!stations.lock(stationId)) {
            return "Stația trebuie să fie activă.";
        }
        Map<String, Object> old = id == 0 ? null : equipment.find("rezervoare", id, stationId);
        if (id != 0 && old == null) {
            return "Rezervorul nu aparține stației selectate.";
        }
        boolean sameFuel = old != null && number(old, "id_tip_carburant") == request.getCarburantId();
        if (!sameFuel && !equipment.fuelExists(request.getCarburantId())) {
            return "Alege un carburant activ.";
        }
        if (equipment.duplicate("rezervoare", stationId, request.getNumar(), id)) {
            return "Numărul rezervorului este deja folosit.";
        }
        BigDecimal stock = old == null ? request.getStocInitial() : (BigDecimal) old.get("stoc_curent");
        if (stock.compareTo(request.getCapacitate()) > 0 || request.getMinim().compareTo(request.getCapacitate()) > 0) {
            return "Capacitatea trebuie să acopere stocul și nivelul minim.";
        }
        if (old != null && number(old, "id_tip_carburant") != request.getCarburantId() && stock.signum() != 0) {
            return "Carburantul se poate schimba numai după golirea rezervorului.";
        }
        equipment.saveTank(stationId, id, request);
        logger.info("Rezervor {} salvat in statia {}", id, stationId);
        return null;
    }

    // Duza poate lua carburant numai dintr-un rezervor al statiei pompei.
    public String nozzle(long stationId, long id, AdminRequest.Duza request) {
        if (!stations.lock(stationId)) {
            return "Stația trebuie să fie activă.";
        }
        Map<String, Object> old = id == 0 ? null : equipment.find("duze", id, stationId);
        if (id != 0 && old == null) {
            return "Duza nu aparține stației selectate.";
        }
        if (equipment.find("pompe", request.getPompaId(), stationId) == null
                || equipment.find("rezervoare", request.getRezervorId(), stationId) == null) {
            return "Pompa și rezervorul trebuie să fie din această stație.";
        }
        if (equipment.duplicate("duze", request.getPompaId(), request.getNumar(), id)) {
            return "Numărul duzei este deja folosit la pompă.";
        }
        if (old != null && equipment.nozzleHistory(id)
                && (number(old, "id_pompa") != request.getPompaId() || number(old, "numar") != request.getNumar())) {
            return "Duza cu istoric nu poate fi mutată la altă pompă sau renumerotată.";
        }
        equipment.saveNozzle(id, request);
        logger.info("Duza {} salvata in statia {}", id, stationId);
        return null;
    }

    // Conectorul este verificat fata de statia EV, tipul activ si sesiunile in desfasurare.
    public String connector(long stationId, long id, AdminRequest.Conector request) {
        if (!stations.lock(stationId)) {
            return "Stația trebuie să fie activă.";
        }
        Map<String, Object> old = id == 0 ? null : equipment.find("conectori", id, stationId);
        if (id != 0 && old == null) {
            return "Conectorul nu aparține stației selectate.";
        }
        boolean sameType = old != null && number(old, "id_tip_conector") == request.getTipConectorId();
        if (equipment.find("statii-ev", request.getStatieEvId(), stationId) == null
                || (!sameType && !equipment.connectorTypeExists(request.getTipConectorId()))) {
            return "Alege stația EV proprie și un tip de conector activ.";
        }
        if (equipment.duplicate("conectori", request.getStatieEvId(), request.getNumar(), id)) {
            return "Numărul conectorului este deja folosit.";
        }
        if (old != null && equipment.charging(id, false)) {
            return "Conectorul are o încărcare în desfășurare.";
        }
        if (old != null && equipment.connectorHistory(id) && (number(old, "id_statie_ev") != request.getStatieEvId()
                || number(old, "id_tip_conector") != request.getTipConectorId() || number(old, "numar") != request.getNumar())) {
            return "Conectorul cu istoric nu poate fi mutat, renumerotat sau schimbat ca tip.";
        }
        equipment.saveConnector(id, request);
        logger.info("Conector {} salvat in statia {}", id, stationId);
        return null;
    }

    // Citeste ID-urile numerice din randul JDBC, fara conversii de text sau exceptii proprii.
    private long number(Map<String, Object> row, String key) {
        return ((Number) row.get(key)).longValue();
    }
}
