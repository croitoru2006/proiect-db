package ro.fuelflow.server.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ro.fuelflow.server.dto.bonuri.BonRequest.VanzareId;
import ro.fuelflow.server.dto.incidente.IncidentRequest;
import ro.fuelflow.server.dto.incidente.IncidentResponse;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.models.VanzareSelectata;
import ro.fuelflow.server.repositories.IncidenteRepository;
import ro.fuelflow.server.repositories.StatieRepository;

import java.util.List;
import java.util.Locale;

// Permite raportarea si consultarea incidentelor, fara schimbari de stare din contul casierului.
@Service
public class IncidenteService {

    private static final Logger logger = LoggerFactory.getLogger(IncidenteService.class);

    private final IncidenteRepository incidents;
    private final VanzariService sales;
    private final StatieRepository stations;

    // Spring injecteaza repository-ul si regulile comune pentru vanzarile neplatite.
    public IncidenteService(IncidenteRepository incidents,
                            VanzariService sales,
                            StatieRepository stations) {

        this.incidents = incidents;
        this.sales = sales;
        this.stations = stations;
    }

    // Returneaza controllerului incidentele statiei autentificate.
    public List<IncidentResponse> list(long stationId) {
        return incidents.list(stationId);
    }

    // Returneaza istoricul actualizat sau null daca selectia are deja un incident.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public List<IncidentResponse> report(Angajat employee, IncidentRequest request) {
        if (!stations.lock(employee.getIdStatie())) {
            return null;
        }

        List<VanzareSelectata> selected = sales.lockUnpaid(request.getVanzari(), employee.getIdStatie());

        if (selected == null) {
            return null;
        }

        for (VanzareSelectata row : selected) {
            if (row.getStareIncident() != null) {
                logger.warn("Raportare refuzata: vanzarea are deja un incident");
                return null;
            }
        }

        String plate = request.getInmatriculare().strip().toUpperCase(Locale.ROOT);
        String description = request.getDescriere() == null ? "" : request.getDescriere().strip();

        for (VanzareId sale : request.getVanzari()) {
            incidents.create(sale, employee.getIdAngajat(), plate, description);
        }

        logger.info("{} incidente raportate de angajatul {}, statie {}",
                selected.size(), employee.getIdAngajat(), employee.getIdStatie());

        return incidents.list(employee.getIdStatie());
    }

    // ManagerController foloseste aceasta operatie; plata si bonul vanzarii raman neschimbate.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public List<IncidentResponse> changeState(Angajat employee, long id, String state) {
        if (!stations.lock(employee.getIdStatie()) || !incidents.changeState(id, employee.getIdStatie(), state)) {
            logger.warn("Schimbare stare incident {} refuzata pentru statia {}", id, employee.getIdStatie());
            return null;
        }
        logger.info("Incident {} -> {}, manager {}, statie {}", id, state, employee.getIdAngajat(), employee.getIdStatie());
        return incidents.list(employee.getIdStatie());
    }

    // Administratorul foloseste aceeasi operatie in statia selectata; raportul retelei ramane separat.
}
