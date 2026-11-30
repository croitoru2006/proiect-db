package ro.fuelflow.server.repositories;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import ro.fuelflow.server.models.Angajat;
import ro.fuelflow.server.mappers.AngajatRowMapper;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Repository
public class AngajatRepository {

    private static final Logger logger =
            LoggerFactory.getLogger(AngajatRepository.class);

    private final JdbcTemplate jdbcTemplate;
    private final AngajatRowMapper rowMapper;

    public AngajatRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = new AngajatRowMapper();
    }

    public Optional<Angajat> findByUsername(String username) {

        logger.debug("Citire cont eligibil prin Q01 parametrizata");

        // Q01 - Conturile angajatilor activi care se pot autentifica.
        // Varianta parametrizata dupa utilizator.
        String sql = """
                SELECT a.id_angajat,
                       a.utilizator,
                       a.parola_hash,
                       UPPER(a.functie) AS functie,
                       a.id_statie,
                       a.activ
                FROM ANGAJAT a
                LEFT JOIN STATIE s ON s.id_statie = a.id_statie
                WHERE a.activ = TRUE
                  AND (a.functie = 'admin' OR s.activ = TRUE)
                  AND a.utilizator = ?
                """;

        List<Angajat> angajati = jdbcTemplate.query(
                sql,
                rowMapper,
                username
        );

        logger.debug("Conturi eligibile gasite: {}", angajati.size());
        return angajati.stream().findFirst();
    }
}
