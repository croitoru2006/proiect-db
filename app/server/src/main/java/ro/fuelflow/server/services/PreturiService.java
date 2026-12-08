package ro.fuelflow.server.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.fuelflow.server.dto.admin.AdminRequest;
import ro.fuelflow.server.dto.admin.RaportResponse.Sectiune;
import ro.fuelflow.server.repositories.EchipamenteRepository;
import ro.fuelflow.server.repositories.PreturiRepository;
import ro.fuelflow.server.repositories.StatieRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Confirma pretul ales de admin; sugestia este informativa, iar istoricul este gestionat de procedurile SQL.
@Service
public class PreturiService {

    private static final Logger logger = LoggerFactory.getLogger(PreturiService.class);
    private final PreturiRepository prices;
    private final EchipamenteRepository equipment;
    private final StatieRepository stations;

    // Spring injecteaza citirile de preturi si verificarile statiei si carburantului.
    public PreturiService(PreturiRepository prices, EchipamenteRepository equipment, StatieRepository stations) {
        this.prices = prices;
        this.equipment = equipment;
        this.stations = stations;
    }

    // Returneaza cele patru tabele de preturi dintr-o singura tranzactie de citire.
    @Transactional(readOnly = true)
    public List<Sectiune> list(long stationId) {
        return List.of(new Sectiune("Prețuri curente", prices.current(stationId)),
                new Sectiune("Preț sugerat", prices.suggested(stationId)),
                new Sectiune("Istoric prețuri", prices.history(stationId)),
                new Sectiune("Achiziții", prices.purchases(stationId)));
    }

    // Verifica datele inainte de P01/P02 si pastreaza atomic inchiderea perioadei vechi si deschiderea celei noi.
    @Transactional
    public String change(long stationId, AdminRequest.Pret request) {
        if (!stations.lock(stationId)) {
            return "Stația trebuie să fie activă.";
        }
        Long fuelId = "CARBURANT".equals(request.getTip()) ? request.getCarburantId() : null;
        if ("CARBURANT".equals(request.getTip()) && (fuelId == null || !equipment.fuelExists(fuelId))) {
            return "Alege un carburant activ.";
        }
        if ("EV".equals(request.getTip()) && (!valid(request.getCost(), 8, false)
                || !valid(request.getAdaos(), 3, true) || !valid(request.getTva(), 3, true)
                || request.getTva().compareTo(new BigDecimal("100")) > 0)) {
            return "Verifică prețul de achiziție, adaosul și TVA-ul pentru EV.";
        }
        LocalDate last = prices.lastDate(stationId, fuelId);
        if (last != null && !request.getInceput().isAfter(last)) {
            return "Noua perioadă trebuie să înceapă după " + last.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")) + ".";
        }
        prices.change(stationId, request);
        logger.info("Pret {} schimbat pentru statia {}, inceput={}", request.getTip(), stationId, request.getInceput());
        return null;
    }

    // Verifica limitele DECIMAL ale procedurii, fara rotunjiri ascunse.
    private boolean valid(BigDecimal value, int integerDigits, boolean allowZero) {
        return value != null && (allowZero ? value.signum() >= 0 : value.signum() > 0)
                && value.scale() <= 2 && value.precision() - value.scale() <= integerDigits;
    }
}
