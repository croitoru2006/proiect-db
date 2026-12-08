package ro.fuelflow.server.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ro.fuelflow.server.dto.bonuri.BonRequest;
import ro.fuelflow.server.dto.bonuri.BonResponse;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.models.VanzareSelectata;
import ro.fuelflow.server.repositories.BonuriRepository;
import ro.fuelflow.server.repositories.StatieRepository;
import ro.fuelflow.server.repositories.VanzariRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Coordoneaza emiterea si anularea; @Transactional protejeaza impreuna bonul, vanzarile si platile.
@Service
public class BonuriService {

    private static final Logger logger = LoggerFactory.getLogger(BonuriService.class);

    private final BonuriRepository receipts;
    private final VanzariRepository sales;
    private final VanzariService availability;
    private final StatieRepository stations;

    // Spring injecteaza clasele SQL si regulile comune de disponibilitate.
    public BonuriService(BonuriRepository receipts,
                         VanzariRepository sales,
                         VanzariService availability,
                         StatieRepository stations) {

        this.receipts = receipts;
        this.sales = sales;
        this.availability = availability;
        this.stations = stations;
    }

    // Returneaza bonul emis catre controller; refuzurile se decid inainte de prima scriere.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BonResponse issue(Angajat employee, BonRequest request) {
        if (!stations.lock(employee.getIdStatie())) {
            return null;
        }

        List<VanzareSelectata> selected = availability.lockUnpaid(request.getVanzari(), employee.getIdStatie());

        if (selected == null) {
            return null;
        }

        BigDecimal total = BigDecimal.ZERO;

        for (VanzareSelectata sale : selected) {
            total = total.add(sale.getValoare());
        }

        if (total.signum() <= 0 || request.getNumerar().add(request.getCard()).compareTo(total) != 0) {
            logger.warn("Incasare refuzata: numerar {} + card {} nu corespund totalului {}",
                    request.getNumerar(), request.getCard(), total);
            return null;
        }

        long id = receipts.create(employee.getIdStatie(), employee.getIdAngajat());

        for (BonRequest.VanzareId sale : request.getVanzari()) {
            sales.attach(sale, id);
        }

        receipts.pay(id, "numerar", request.getNumerar());
        receipts.pay(id, "card", request.getCard());

        // Starea incidentelor nu se modifica prin incasare; managerul o gestioneaza separat.
        logger.info("Bon {} emis: {} vanzari, {} lei, casier {}, statie {}",
                id, selected.size(), total, employee.getIdAngajat(), employee.getIdStatie());

        return receipts.detail(id, employee.getIdStatie(), issuer(employee));
    }

    // Returneaza istoricul propriu catre controller, filtrat dupa zi si statia curenta.
    public List<BonResponse> list(Angajat employee, LocalDate day) {
        return receipts.list(employee.getIdStatie(), issuer(employee), day);
    }

    // Returneaza bonul accesibil sau null pentru un ID care nu apartine casierului.
    public BonResponse detail(Angajat employee, long id) {
        return receipts.detail(id, employee.getIdStatie(), issuer(employee));
    }

    // Returneaza si liniile dinaintea T05, pentru marcajul temporar din client; nu schimba schema.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BonResponse cancel(Angajat employee, long id) {
        if (!stations.lock(employee.getIdStatie())) {
            return null;
        }

        BonResponse receipt = receipts.detail(id, employee.getIdStatie(), issuer(employee));

        if (receipt == null || !"valid".equals(receipt.getStare())) {
            logger.warn("Anulare refuzata: bon {} inexistent, anulat sau emis de alt casier", id);
            return null;
        }

        receipts.cancel(id, employee.getIdStatie(), issuer(employee));
        receipt.setStare("anulat");

        logger.info("Bon {} anulat de casierul {}; vanzarile revin la incasare", id, employee.getIdAngajat());
        return receipt;
    }

    // Administratorul poate consulta si anula orice bon al statiei selectate; celelalte roluri doar bonurile proprii.
    private Long issuer(Angajat employee) {
        return "ADMIN".equals(employee.getFunctie()) ? null : employee.getIdAngajat();
    }
}
