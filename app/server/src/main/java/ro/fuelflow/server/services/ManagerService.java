package ro.fuelflow.server.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.fuelflow.server.dto.manager.DashboardResponse;
import ro.fuelflow.server.dto.manager.StocResponse;
import ro.fuelflow.server.dto.comenzi.ComandaResponse;
import ro.fuelflow.server.repositories.ComenziRepository;
import ro.fuelflow.server.repositories.ManagerRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

// Asambleaza o imagine coerenta a statiei pentru dashboard; nu gestioneaza preturi sau date de admin.
@Service
public class ManagerService {

    private static final Logger logger = LoggerFactory.getLogger(ManagerService.class);

    private final ManagerRepository overview;
    private final ComenziRepository orders;

    // Spring injecteaza citirile deja separate pe responsabilitati.
    public ManagerService(ManagerRepository overview, ComenziRepository orders) {
        this.overview = overview;
        this.orders = orders;
    }

    // Returneaza indicatorii zilei si listele de lucru dintr-o singura tranzactie de citire.
    @Transactional(readOnly = true)
    public DashboardResponse dashboard(Long stationId, LocalDate day) {
        DashboardResponse result = overview.summary(stationId, day, day);
        result.setZi(day);
        result.setProduse(overview.products(stationId, day, day));
        result.setActivitate(overview.activity(stationId, day, day));
        result.setStocuri(overview.stocks(stationId));
        List<ComandaResponse> openOrders = new ArrayList<>();
        for (ComandaResponse order : orders.list(stationId)) {
            if ("plasata".equals(order.getStare())) {
                openOrders.add(order);
            }
        }
        result.setComenzi(openOrders);

        long salesCount = 0;
        for (DashboardResponse.Produs product : result.getProduse()) {
            salesCount += product.getVanzari();
        }
        result.setVanzari(salesCount);
        result.setComenziDeschise(result.getComenzi().size());

        long alerts = 0;
        for (StocResponse stock : result.getStocuri()) {
            if (stock.isAlerta()) {
                alerts++;
            }
        }
        result.setAlerte(alerts);
        result.setIncidente(overview.activeIncidents(stationId));
        logger.debug("Dashboard statie {}: {} bonuri valide, {} vanzari, {} comenzi in asteptare",
                stationId, result.getBonuri(), result.getVanzari(), result.getComenziDeschise());
        return result;
    }

    // Returneaza stocurile controllerului, cu filtrul de statie stabilit din cont.
    public List<StocResponse> stocks(long stationId) {
        logger.debug("Citire Q05: stocuri si alerte pentru statia {}", stationId);
        return overview.stocks(stationId);
    }
}
