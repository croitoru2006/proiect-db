package ro.fuelflow.server.repositories;

import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ro.fuelflow.server.dto.bonuri.BonRequest.VanzareId;
import ro.fuelflow.server.dto.vanzari.VanzareResponse;
import ro.fuelflow.server.models.VanzareSelectata;

import java.util.List;

// Citeste V01/Q04 si blocheaza randurile reale atunci cand o operatie urmeaza sa le foloseasca.
@Repository
public class VanzariRepository {

    private final JdbcTemplate jdbc;

    // Spring injecteaza accesul JDBC; maparea coloanelor este realizata de Spring.
    public VanzariRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Returneaza vanzarile neplatite; cele raportate raman numai in panoul de incidente.
    public List<VanzareResponse> findUnpaid(long stationId) {
        String sql = """
                SELECT tip, id_vanzare, numar_echipament, numar_duza, produs,
                       cantitate, unitate, pret_unitar, valoare, data_ora, stare
                FROM v_vanzari
                WHERE id_statie = ? AND stare = 'neplatita'
                ORDER BY data_ora, tip, id_vanzare
                """;

        return jdbc.query(sql, new DataClassRowMapper<>(VanzareResponse.class), stationId);
    }

    // Returneaza simulatorului vanzarea creata, prin aceeasi vedere folosita de casier.
    public VanzareResponse findOne(String type, long id, long stationId) {
        String sql = """
                SELECT tip, id_vanzare, numar_echipament, numar_duza, produs,
                       cantitate, unitate, pret_unitar, valoare, data_ora, stare
                FROM v_vanzari WHERE tip = ? AND id_vanzare = ? AND id_statie = ?
                """;

        List<VanzareResponse> rows = jdbc.query(sql, new DataClassRowMapper<>(VanzareResponse.class),
                type, id, stationId);
        return rows.isEmpty() ? null : rows.getFirst();
    }

    // Returneaza serviciului randul blocat sau null daca vanzarea nu apartine statiei.
    public VanzareSelectata lock(VanzareId sale, long stationId) {
        String sql;

        if ("ALIMENTARE".equals(sale.getTip())) {
            sql = """
                    SELECT ROUND(a.litri * a.pret_litru, 2) AS valoare,
                           a.id_bon, TRUE AS finalizata, i.stare AS stare_incident
                    FROM ALIMENTARE a
                    JOIN DUZA d ON d.id_duza = a.id_duza
                    JOIN POMPA p ON p.id_pompa = d.id_pompa
                    LEFT JOIN INCIDENT_NEPLATA i ON i.id_alimentare = a.id_alimentare
                    WHERE a.id_alimentare = ? AND p.id_statie = ?
                    FOR UPDATE
                    """;
        } else {
            sql = """
                    SELECT ROUND(a.kwh * a.pret_kwh, 2) AS valoare,
                           a.id_bon, a.data_ora_sfarsit IS NOT NULL AS finalizata,
                           i.stare AS stare_incident
                    FROM INCARCARE_EV a
                    JOIN CONECTOR c ON c.id_conector = a.id_conector
                    JOIN STATIE_EV s ON s.id_statie_ev = c.id_statie_ev
                    LEFT JOIN INCIDENT_NEPLATA i ON i.id_incarcare = a.id_incarcare
                    WHERE a.id_incarcare = ? AND s.id_statie = ?
                    FOR UPDATE
                    """;
        }

        List<VanzareSelectata> rows = jdbc.query(
                sql,
                new DataClassRowMapper<>(VanzareSelectata.class),
                sale.getId(),
                stationId
        );

        return rows.isEmpty() ? null : rows.getFirst();
    }

    // Leaga vanzarea deja blocata de bonul creat, in tranzactia serviciului de incasare.
    public void attach(VanzareId sale, long receiptId) {
        String sql = "ALIMENTARE".equals(sale.getTip())
                ? "UPDATE ALIMENTARE SET id_bon = ? WHERE id_alimentare = ?"
                : "UPDATE INCARCARE_EV SET id_bon = ? WHERE id_incarcare = ?";

        jdbc.update(sql, receiptId, sale.getId());
    }
}
