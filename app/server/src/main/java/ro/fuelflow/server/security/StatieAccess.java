package ro.fuelflow.server.security;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.repositories.AngajatRepository;
import ro.fuelflow.server.repositories.StatieRepository;

// Reciteste contul pentru a aplica dezactivarea sau mutarea angajatului chiar daca JWT-ul nu a expirat.
@Component
public class StatieAccess {

    private static final Logger logger = LoggerFactory.getLogger(StatieAccess.class);

    private final AngajatRepository employees;
    private final StatieRepository stations;
    private final HttpServletRequest request;

    // Spring injecteaza repository-ul comun; controller-ele primesc acest bean prin constructor.
    public StatieAccess(AngajatRepository employees, StatieRepository stations, HttpServletRequest request) {
        this.employees = employees;
        this.stations = stations;
        this.request = request;
    }

    public boolean stationExists(long id) {
        return stations.name(id) != null;
    }

    // Returneaza operatorul statiei; rolul si statia trebuie sa corespunda in cont si in JWT.
    public Angajat current(Jwt jwt) {
        Angajat employee = verified(jwt);
        if (employee == null) {
            return null;
        }
        if (employee.isAdmin()) {
            // Headerul stabileste doar contextul de lucru al adminului, nu modifica statia contului in baza.
            String chosen = request.getHeader("X-Station-ID");
            if (chosen == null || !chosen.matches("[1-9][0-9]{0,9}")) {
                return null;
            }
            long stationId = Long.parseLong(chosen);
            String name = stations.name(stationId);
            if (name == null) {
                return null;
            }
            return employee.withStation(stationId, name);
        }
        Number station = jwt.getClaim("stationId");

        if (station == null
                || employee.getIdStatie() == null
                || employee.getIdStatie().longValue() != station.longValue()) {

            logger.warn("Sesiune refuzata: contul sau statia s-a modificat");
            return null;
        }

        return employee;
    }

    // Endpoint-urile managerului refuza un casier chiar daca apartine aceleiasi statii.
    public Angajat manager(Jwt jwt) {
        Angajat employee = current(jwt);
        if (employee == null || !employee.canManage()) {
            return null;
        }
        return employee;
    }

    // Verifica identitatea administrativa fara a cere o statie, pentru listele globale si rapoarte.
    public Angajat admin(Jwt jwt) {
        Angajat employee = verified(jwt);
        if (employee == null || !employee.isAdmin()) {
            return null;
        }
        return employee;
    }

    // Recitirea contului invalideaza imediat un token dupa dezactivare sau schimbarea rolului.
    private Angajat verified(Jwt jwt) {
        Angajat employee = employees.findByUsername(jwt.getClaimAsString("username"));
        if (employee == null || !employee.getFunctie().equals(jwt.getClaimAsString("role"))
                || !employee.getIdAngajat().toString().equals(jwt.getSubject())) {
            return null;
        }
        return employee;
    }
}
