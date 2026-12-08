package ro.fuelflow.server.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.fuelflow.server.dto.admin.RaportResponse;
import ro.fuelflow.server.dto.admin.RaportResponse.Sectiune;
import ro.fuelflow.server.dto.manager.DashboardResponse;
import ro.fuelflow.server.repositories.ManagerRepository;
import ro.fuelflow.server.repositories.RapoarteRepository;

import java.time.LocalDate;
import java.util.List;

// Raport financiar si operational pe un interval; nu denumeste incasarile profit.
@Service
public class RapoarteService {

    private static final Logger logger = LoggerFactory.getLogger(RapoarteService.class);
    private final ManagerRepository totals;
    private final RapoarteRepository reports;

    // Spring injecteaza interogarile deja separate de prezentarea raportului.
    public RapoarteService(ManagerRepository totals, RapoarteRepository reports) {
        this.totals = totals;
        this.reports = reports;
    }

    // Returneaza sumarul si detaliile din aceeasi imagine tranzactionala a bazei.
    @Transactional(readOnly = true)
    public RaportResponse generate(Long station, LocalDate from, LocalDate to) {
        DashboardResponse summary = totals.summary(station, from, to);
        summary.setZi(from);
        summary.setProduse(totals.products(station, from, to));
        long salesCount = 0;
        for (DashboardResponse.Produs product : summary.getProduse()) {
            salesCount += product.getVanzari();
        }
        summary.setVanzari(salesCount);
        logger.info("Raport generat: statie={}, de la={}, pana la={}", station, from, to);
        return new RaportResponse(from, to, summary, List.of(
                new Sectiune("Vânzări", reports.sales(station, from, to)),
                new Sectiune("Angajați", reports.activity(station, from, to)),
                new Sectiune("Bonuri", reports.receipts(station, from, to)),
                new Sectiune("Plăți", reports.payments(station, from, to)),
                new Sectiune("Livrări", reports.deliveries(station, from, to)),
                new Sectiune("Incidente", reports.incidents(station, from, to))));
    }
}
