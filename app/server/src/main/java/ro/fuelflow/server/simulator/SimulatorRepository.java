package ro.fuelflow.server.simulator;

import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ro.fuelflow.server.repositories.SqlInsert;
import ro.fuelflow.server.simulator.dto.SimulatorOptions;
import ro.fuelflow.server.simulator.dto.SimulatorRequest;

import java.time.LocalDateTime;
import java.util.List;

// SQL-ul echipamentelor auxiliare este separat de operatiile casierului.
@Repository
public class SimulatorRepository {

    private final JdbcTemplate jdbc;
    private final SqlInsert inserts;

    // Spring injecteaza accesul JDBC; simulatorul foloseste aceleasi triggere SQL ca echipamentele reale.
    public SimulatorRepository(JdbcTemplate jdbc, SqlInsert inserts) {
        this.jdbc = jdbc;
        this.inserts = inserts;
    }

    // Adapteaza Q13, Q17, Q19 si Q06; returneaza optiunile active catre SimulatorService.
    public SimulatorOptions options() {
        String stationSql = "SELECT id_statie AS id, denumire FROM STATIE WHERE activ = TRUE ORDER BY denumire";
        List<SimulatorOptions.Statie> stations = jdbc.query(
                stationSql, new DataClassRowMapper<>(SimulatorOptions.Statie.class));

        String pointSql = """
                SELECT p.id_statie AS statie_id, 'ALIMENTARE' AS tip,
                       p.id_pompa AS echipament_id, p.numar AS numar_echipament,
                       d.id_duza AS id, d.numar, tc.denumire AS produs, 'l' AS unitate,
                       pc.pret AS pret_unitar, r.stoc_curent AS disponibil, NULL AS putere_kw
                FROM DUZA d
                JOIN POMPA p ON p.id_pompa = d.id_pompa
                JOIN STATIE s ON s.id_statie = p.id_statie
                JOIN REZERVOR r ON r.id_rezervor = d.id_rezervor AND r.id_statie = p.id_statie
                JOIN TIP_CARBURANT tc ON tc.id_tip_carburant = r.id_tip_carburant
                JOIN PRET_CARBURANT pc ON pc.id_statie = p.id_statie AND pc.id_tip_carburant = r.id_tip_carburant
                WHERE s.activ = TRUE AND p.activ = TRUE AND d.activ = TRUE AND tc.activ = TRUE
                  AND pc.data_inceput <= CURRENT_DATE
                  AND (pc.data_sfarsit IS NULL OR pc.data_sfarsit >= CURRENT_DATE)
                UNION ALL
                SELECT se.id_statie, 'INCARCARE_EV', se.id_statie_ev, se.numar,
                       c.id_conector, c.numar, CONCAT('Electric ', tc.denumire), 'kWh',
                       pe.pret_kwh, NULL, c.putere_kw
                FROM CONECTOR c
                JOIN STATIE_EV se ON se.id_statie_ev = c.id_statie_ev
                JOIN STATIE s ON s.id_statie = se.id_statie
                JOIN TIP_CONECTOR tc ON tc.id_tip_conector = c.id_tip_conector
                JOIN PRET_EV pe ON pe.id_statie = se.id_statie
                WHERE s.activ = TRUE AND se.activ = TRUE AND c.activ = TRUE AND tc.activ = TRUE
                  AND pe.data_inceput <= CURRENT_DATE
                  AND (pe.data_sfarsit IS NULL OR pe.data_sfarsit >= CURRENT_DATE)
                  AND NOT EXISTS (
                      SELECT 1 FROM INCARCARE_EV i
                      WHERE i.id_conector = c.id_conector AND i.data_ora_sfarsit IS NULL)
                ORDER BY statie_id, tip, numar_echipament, numar
                """;

        List<SimulatorOptions.Punct> points = jdbc.query(
                pointSql, new DataClassRowMapper<>(SimulatorOptions.Punct.class));
        return new SimulatorOptions(stations, points);
    }

    // Salveaza cantitatea finalizata; T01/T02 preiau pretul si TVA-ul fara calcule duplicate in Java.
    public long create(SimulatorRequest request) {
        if ("ALIMENTARE".equals(request.getTip())) {
            // Citirea separata permite triggerului T01 sa actualizeze REZERVOR la INSERT.
            Long fuelType = jdbc.queryForObject(
                    "SELECT r.id_tip_carburant FROM DUZA d JOIN REZERVOR r ON r.id_rezervor = d.id_rezervor "
                            + "JOIN POMPA p ON p.id_pompa = d.id_pompa WHERE d.id_duza = ? AND p.id_statie = ?",
                    Long.class,
                    request.getPunctId(),
                    request.getStatieId()
            );

            String sql = """
                    INSERT INTO ALIMENTARE(
                        id_duza, id_tip_carburant, id_bon, data_ora, litri, pret_litru, tva_procent)
                    VALUES(?, ?, NULL, ?, ?, 0, 0)
                    """;

            return inserts.execute(sql, request.getPunctId(), fuelType,
                    request.getInceput(), request.getCantitate());
        }

        String sql = """
                INSERT INTO INCARCARE_EV(
                    id_conector, id_bon, data_ora_start, data_ora_sfarsit, kwh, pret_kwh, tva_procent)
                VALUES(?, NULL, ?, ?, ?, 0, 0)
                """;

        return inserts.execute(sql, request.getPunctId(), request.getInceput(),
                LocalDateTime.now(), request.getCantitate());
    }
}
