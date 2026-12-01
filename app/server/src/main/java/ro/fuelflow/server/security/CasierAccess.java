package ro.fuelflow.server.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.repositories.AngajatRepository;

// Reciteste contul pentru a aplica dezactivarea sau mutarea angajatului chiar daca JWT-ul nu a expirat.
@Component
public class CasierAccess {

    private static final Logger logger = LoggerFactory.getLogger(CasierAccess.class);

    private final AngajatRepository employees;

    // Spring injecteaza repository-ul comun; controller-ele primesc acest bean prin constructor.
    public CasierAccess(AngajatRepository employees) {
        this.employees = employees;
    }

    // Returneaza casierul verificat catre controller; null impune reautentificarea clientului.
    public Angajat current(Jwt jwt) {
        Angajat employee = employees.findByUsername(jwt.getClaimAsString("username")).orElse(null);
        Number station = jwt.getClaim("stationId");

        if (employee == null || station == null
                || !"CASIER".equals(employee.getFunctie())
                || !employee.getIdAngajat().toString().equals(jwt.getSubject())
                || employee.getIdStatie() == null
                || employee.getIdStatie().longValue() != station.longValue()) {

            logger.warn("Sesiune refuzata: contul sau statia s-a modificat");
            return null;
        }

        return employee;
    }
}
