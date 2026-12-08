package ro.fuelflow.server.repositories;

import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ro.fuelflow.server.dto.bonuri.BonRequest.VanzareId;
import ro.fuelflow.server.dto.incidente.IncidentResponse;

import java.util.List;

// Citeste V05/Q08 si inregistreaza incidente; casierul nu are operatii SQL pentru editarea starii.
@Repository
public class IncidenteRepository {

    private final JdbcTemplate jdbc;
    private final SqlInsert inserts;

    // Spring injecteaza accesul SQL comun folosit in tranzactia serviciului.
    public IncidenteRepository(JdbcTemplate jdbc, SqlInsert inserts) {
        this.jdbc = jdbc;
        this.inserts = inserts;
    }

    // Returneaza serviciului istoricul statiei, cu plata afisata separat de starea incidentului.
    public List<IncidentResponse> list(long stationId) {
        String sql = """
                SELECT id_incident AS id, tip, id_vanzare, produs, valoare_datorata AS valoare,
                       nr_inmatriculare AS inmatriculare, descriere, data_ora, stare,
                       stare_vanzare = 'platita' AS achitat
                FROM v_incidente
                WHERE id_statie = ?
                ORDER BY data_ora DESC, id_incident DESC
                """;

        return jdbc.query(sql, new DataClassRowMapper<>(IncidentResponse.class), stationId);
    }

    // Creeaza incidentul deschis pentru exact o vanzare; nu dubleaza statia sau valoarea datorata.
    public void create(VanzareId sale, long employeeId, String plate, String description) {
        String sql = """
                INSERT INTO INCIDENT_NEPLATA(
                    id_alimentare, id_incarcare, id_angajat, nr_inmatriculare, descriere, data_ora, stare)
                VALUES(?, ?, ?, ?, ?, CURRENT_TIMESTAMP, 'deschis')
                """;

        Long fuelId = "ALIMENTARE".equals(sale.getTip()) ? sale.getId() : null;
        Long electricId = "INCARCARE_EV".equals(sale.getTip()) ? sale.getId() : null;
        inserts.execute(sql, fuelId, electricId, employeeId, plate, description);
    }

    // Verifica apartenenta la statie si modifica numai starea; serviciul a blocat deja statia.
    public boolean changeState(long id, long stationId, String state) {
        List<Long> found = jdbc.queryForList(
                "SELECT id_incident FROM v_incidente WHERE id_incident = ? AND id_statie = ?", Long.class, id, stationId);
        if (found.isEmpty()) {
            return false;
        }
        jdbc.update("UPDATE INCIDENT_NEPLATA SET stare = ? WHERE id_incident = ?", state, id);
        return true;
    }
}
