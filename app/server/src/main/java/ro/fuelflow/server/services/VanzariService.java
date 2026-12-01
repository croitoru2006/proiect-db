package ro.fuelflow.server.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ro.fuelflow.server.dto.bonuri.BonRequest.VanzareId;
import ro.fuelflow.server.dto.vanzari.VanzareResponse;
import ro.fuelflow.server.models.VanzareSelectata;
import ro.fuelflow.server.repositories.VanzariRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Reuneste regulile de disponibilitate comune incasarii si raportarii incidentelor.
@Service
public class VanzariService {

    private static final Logger logger = LoggerFactory.getLogger(VanzariService.class);
    private final VanzariRepository repository;

    // Spring injecteaza repository-ul care cunoaste SQL-ul vanzarilor.
    public VanzariService(VanzariRepository repository) {
        this.repository = repository;
    }

    // Returneaza lista catre controller pentru polling-ul panoului de vanzari.
    public List<VanzareResponse> list(long stationId) {
        List<VanzareResponse> rows = repository.findUnpaid(stationId);
        logger.debug("Q04: {} vanzari disponibile in statia {}", rows.size(), stationId);
        return rows;
    }

    // Serviciile de scriere primesc vanzarile blocate; null refuza operatia inainte de INSERT.
    public List<VanzareSelectata> lockUnpaid(List<VanzareId> selected, long stationId) {
        Set<String> unique = new HashSet<>();
        List<VanzareSelectata> rows = new ArrayList<>();

        for (VanzareId sale : selected) {
            String key = sale.getTip() + ":" + sale.getId();

            if (!unique.add(key)) {
                logger.warn("Selectie refuzata: vanzarea {} apare de doua ori", key);
                return null;
            }

            VanzareSelectata row = repository.lock(sale, stationId);

            if (row == null || row.getIdBon() != null
                    || !row.isFinalizata() || "inchis".equals(row.getStareIncident())) {

                logger.warn("Selectie refuzata: {} nu mai poate fi incasata in statia {}", key, stationId);
                return null;
            }

            rows.add(row);
        }

        return rows;
    }
}
