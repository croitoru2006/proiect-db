package ro.fuelflow.server.repositories;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

// Serializarea scrierilor pe statie protejeaza numerotarea bonurilor si operatiile concurente.
@Repository
public class StatieRepository {

    private static final Logger logger = LoggerFactory.getLogger(StatieRepository.class);
    private final JdbcTemplate jdbc;

    // Spring injecteaza JdbcTemplate; serviciile apeleaza blocarea numai intr-o tranzactie.
    public StatieRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Returneaza serviciului daca statia activa a fost blocata pana la terminarea tranzactiei.
    public boolean lock(long stationId) {
        List<Long> rows = jdbc.queryForList(
                "SELECT id_statie FROM STATIE WHERE id_statie = ? AND activ = TRUE FOR UPDATE",
                Long.class,
                stationId
        );

        if (rows.isEmpty()) {
            logger.warn("Scriere refuzata: statia {} este inexistenta sau inactiva", stationId);
            return false;
        }

        return true;
    }

    // Administratorul poate selecta si o statie inactiva pentru a-i consulta istoricul.
    public String name(long stationId) {
        List<String> rows = jdbc.queryForList("SELECT denumire FROM STATIE WHERE id_statie = ?", String.class, stationId);
        return rows.isEmpty() ? null : rows.getFirst();
    }
}
