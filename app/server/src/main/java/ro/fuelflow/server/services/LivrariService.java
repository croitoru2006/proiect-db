package ro.fuelflow.server.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ro.fuelflow.server.dto.livrari.LivrareRequest;
import ro.fuelflow.server.dto.livrari.LivrareResponse;
import ro.fuelflow.server.dto.livrari.ReceptieOptions;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.repositories.LivrariRepository;
import ro.fuelflow.server.repositories.StatieRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Receptioneaza comenzi existente; tranzactia lasa triggerele SQL sa actualizeze stocul o singura data.
@Service
public class LivrariService {

    private static final Logger logger = LoggerFactory.getLogger(LivrariService.class);

    private final LivrariRepository deliveries;
    private final StatieRepository stations;

    // Spring injecteaza repository-urile folosite in aceeasi tranzactie.
    public LivrariService(LivrariRepository deliveries, StatieRepository stations) {
        this.deliveries = deliveries;
        this.stations = stations;
    }

    // Returneaza controllerului optiunile de completare a formularului.
    public ReceptieOptions options(long stationId) {
        return deliveries.options(stationId);
    }

    // Returneaza controllerului istoricul unei zile din statia proprie.
    public List<LivrareResponse> list(long stationId, LocalDate day) {
        return deliveries.list(stationId, day);
    }

    // Returneaza receptiile actualizate; toate refuzurile normale sunt verificate inainte de INSERT.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public List<LivrareResponse> receive(Angajat employee, LivrareRequest request) {
        if (!stations.lock(employee.getIdStatie())
                || !deliveries.lockOrder(request.getComandaId(), employee.getIdStatie())) {

            logger.warn("Receptie refuzata: comanda nu mai este disponibila in statia casierului");
            return null;
        }

        if (deliveries.exists(request)) {
            logger.warn("Receptie refuzata: avizul si factura sunt deja inregistrate pentru comanda");
            return null;
        }

        ReceptieOptions options = deliveries.options(employee.getIdStatie());

        if (!validateLines(request, options)) {
            return null;
        }

        long id = deliveries.create(request);

        for (LivrareRequest.Linie line : request.getLinii()) {
            deliveries.addLine(id, line);
        }

        logger.info("Livrare {} receptionata pentru comanda {}, casier {}, statie {}",
                id, request.getComandaId(), employee.getIdAngajat(), employee.getIdStatie());

        return deliveries.list(employee.getIdStatie(), request.getData());
    }

    // Verifica data, restul comenzii si capacitatea cumulata; returneaza decizia catre receive.
    private boolean validateLines(LivrareRequest request, ReceptieOptions options) {
        Map<Long, BigDecimal> usedLines = new HashMap<>();
        Map<Long, BigDecimal> usedTanks = new HashMap<>();

        for (LivrareRequest.Linie line : request.getLinii()) {
            ReceptieOptions.ComandaLinie ordered = findOrderLine(
                    options, request.getComandaId(), line.getLinieComandaId());
            ReceptieOptions.Rezervor tank = findTank(options, line.getRezervorId());

            if (ordered == null || tank == null
                    || !ordered.getCarburantId().equals(tank.getCarburantId())
                    || request.getData().isBefore(ordered.getData())) {

                logger.warn("Receptie refuzata: linie, rezervor, carburant sau data incompatibila");
                return false;
            }

            BigDecimal orderedUsed = usedLines.merge(line.getLinieComandaId(), line.getCantitate(), BigDecimal::add);
            BigDecimal tankUsed = usedTanks.merge(line.getRezervorId(), line.getCantitate(), BigDecimal::add);

            if (orderedUsed.compareTo(ordered.getRamas()) > 0 || tankUsed.compareTo(tank.getLiber()) > 0) {
                logger.warn("Receptie refuzata: cantitatea depaseste comanda sau capacitatea rezervorului");
                return false;
            }
        }

        return true;
    }

    // Gaseste linia in optiunile statiei si o returneaza validarii receptiei.
    private ReceptieOptions.ComandaLinie findOrderLine(ReceptieOptions options, Long orderId, Long lineId) {
        for (ReceptieOptions.ComandaLinie line : options.getComenzi()) {
            if (line.getComandaId().equals(orderId) && line.getLinieId().equals(lineId)) {
                return line;
            }
        }

        return null;
    }

    // Gaseste rezervorul statiei si il returneaza validarii, fara a accesa o alta statie.
    private ReceptieOptions.Rezervor findTank(ReceptieOptions options, Long tankId) {
        for (ReceptieOptions.Rezervor tank : options.getRezervoare()) {
            if (tank.getId().equals(tankId)) {
                return tank;
            }
        }

        return null;
    }
}
