package ro.fuelflow.server.repositories;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ro.fuelflow.server.models.Angajat;

import java.util.List;

// Citeste conturile prin SQL; DataClassRowMapper inlocuieste maparea manuala a coloanelor.
@Repository
public class AngajatRepository {

    private static final Logger logger = LoggerFactory.getLogger(AngajatRepository.class);

    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Angajat> rowMapper = new DataClassRowMapper<>(Angajat.class);

    // Spring injecteaza JdbcTemplate configurat cu DataSource-ul proiectului.
    public AngajatRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Executa Q01 parametrizata; returneaza contul eligibil catre AuthService sau StatieAccess.
    public Angajat findByUsername(String username) {
        String sql = """
                SELECT a.id_angajat, a.id_statie, UPPER(a.functie) AS functie,
                       a.utilizator, a.parola_hash, a.activ,
                       a.nume, a.prenume, s.denumire AS nume_statie
                FROM ANGAJAT a
                LEFT JOIN STATIE s ON s.id_statie = a.id_statie
                WHERE a.activ = TRUE
                  AND (a.functie = 'admin' OR s.activ = TRUE)
                  AND a.utilizator = ?
                """;

        List<Angajat> rows = jdbcTemplate.query(sql, rowMapper, username);
        logger.debug("Q01: {} conturi eligibile", rows.size());
        if (rows.isEmpty()) {
            return null;
        }
        return rows.getFirst();
    }
}
