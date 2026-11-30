package ro.fuelflow.server.mappers;

import org.springframework.jdbc.core.RowMapper;
import ro.fuelflow.server.models.Angajat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;

public class AngajatRowMapper implements RowMapper<Angajat> {
    private static final Logger logger = LoggerFactory.getLogger(AngajatRowMapper.class);

    @Override
    public Angajat mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        // Acest mapper cunoaste doar coloanele SQL, nu DTO-urile de login.
        logger.debug("Mapare rand ANGAJAT");
        Long idAngajat = rs.getLong("id_angajat");
        Long idStatie = rs.getObject("id_statie", Long.class);
        String functie = rs.getString("functie");
        String utilizator = rs.getString("utilizator");
        String parolaHash = rs.getString("parola_hash");
        boolean activ = rs.getBoolean("activ");

        Angajat angajat = new Angajat(
                idAngajat,
                idStatie,
                functie,
                utilizator,
                parolaHash,
                activ
        );

        return angajat;
    }
}
