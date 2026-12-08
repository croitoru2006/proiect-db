package ro.fuelflow.server.repositories;

import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ro.fuelflow.server.dto.comenzi.ComandaOptions;
import ro.fuelflow.server.dto.comenzi.ComandaRequest;
import ro.fuelflow.server.dto.comenzi.ComandaResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// SQL-ul aprovizionarii: Q07/V04 pentru progres, Q14/Q15 pentru formular si scrieri parametrizate.
@Repository
public class ComenziRepository {

    private final JdbcTemplate jdbc;
    private final SqlInsert inserts;

    // Spring injecteaza JDBC si citirea cheilor generate, folosite in tranzactia serviciului.
    public ComenziRepository(JdbcTemplate jdbc, SqlInsert inserts) {
        this.jdbc = jdbc;
        this.inserts = inserts;
    }

    // Returneaza comenzile statiei cu liniile lor, inclusiv istoricul livrat sau anulat.
    public List<ComandaResponse> list(Long stationId) {
        String sql = """
                SELECT c.id_comanda AS id, c.id_furnizor AS furnizor_id, f.denumire AS furnizor,
                       CONCAT(a.nume, ' ', a.prenume) AS angajat, c.data_comanda AS data, c.stare,
                       COALESCE(SUM(v.cantitate_comandata), 0) AS comandat,
                       COALESCE(SUM(v.cantitate_livrata), 0) AS livrat,
                       COALESCE(SUM(v.cantitate_ramasa), 0) AS ramas,
                       c.stare = 'plasata' AND NOT EXISTS (
                           SELECT 1 FROM LIVRARE l WHERE l.id_comanda = c.id_comanda
                       ) AS modificabila
                FROM COMANDA c
                JOIN FURNIZOR f ON f.id_furnizor = c.id_furnizor
                JOIN ANGAJAT a ON a.id_angajat = c.id_angajat
                LEFT JOIN v_comenzi_linii v ON v.id_comanda = c.id_comanda
                WHERE (? IS NULL OR c.id_statie = ?)
                GROUP BY c.id_comanda
                ORDER BY c.data_comanda DESC, c.id_comanda DESC
                """;
        String linesSql = """
                SELECT id_comanda AS comanda_id, id_tip_carburant AS carburant_id, carburant AS produs,
                       cantitate_comandata AS comandat, cantitate_livrata AS livrat, cantitate_ramasa AS ramas
                FROM v_comenzi_linii WHERE (? IS NULL OR id_statie = ?) ORDER BY id_comanda, id_linie_comanda
                """;

        List<ComandaResponse> rows = jdbc.query(sql, new DataClassRowMapper<>(ComandaResponse.class), stationId, stationId);
        Map<Long, ComandaResponse> orders = new HashMap<>();
        for (ComandaResponse order : rows) {
            order.setLinii(new java.util.ArrayList<>());
            orders.put(order.getId(), order);
        }
        List<ComandaResponse.Linie> lines = jdbc.query(
                linesSql, new DataClassRowMapper<>(ComandaResponse.Linie.class), stationId, stationId);
        for (ComandaResponse.Linie line : lines) {
            orders.get(line.getComandaId()).getLinii().add(line);
        }
        return rows;
    }

    // Returneaza doar furnizori activi si carburanti pentru care statia are rezervor.
    public ComandaOptions options(long stationId) {
        String suppliersSql = "SELECT id_furnizor AS id, denumire AS nume FROM FURNIZOR WHERE activ = TRUE ORDER BY denumire";
        String fuelsSql = """
                SELECT DISTINCT t.id_tip_carburant AS id, t.denumire AS nume
                FROM TIP_CARBURANT t JOIN REZERVOR r ON r.id_tip_carburant = t.id_tip_carburant
                WHERE r.id_statie = ? AND t.activ = TRUE ORDER BY t.denumire
                """;
        return new ComandaOptions(
                jdbc.query(suppliersSql, new DataClassRowMapper<>(ComandaOptions.Optiune.class)),
                jdbc.query(fuelsSql, new DataClassRowMapper<>(ComandaOptions.Optiune.class), stationId));
    }

    // Returneaza serviciului daca editarea sau anularea mai este permisa, blocand antetul.
    public boolean lockEditable(long id, long stationId) {
        String sql = """
                SELECT c.id_comanda FROM COMANDA c
                WHERE c.id_comanda = ? AND c.id_statie = ? AND c.stare = 'plasata'
                  AND NOT EXISTS (SELECT 1 FROM LIVRARE l WHERE l.id_comanda = c.id_comanda)
                FOR UPDATE
                """;
        return !jdbc.queryForList(sql, Long.class, id, stationId).isEmpty();
    }

    // Creeaza comanda cu statia si autorul stabiliti pe server; returneaza ID-ul serviciului.
    public long create(long stationId, long employeeId, long supplierId) {
        return inserts.execute("""
                INSERT INTO COMANDA(id_statie, id_angajat, id_furnizor, data_comanda, stare)
                VALUES(?, ?, ?, CURRENT_DATE, 'plasata')
                """, stationId, employeeId, supplierId);
    }

    // Inlocuieste liniile numai dupa verificarea lipsei oricarei receptii; istoricul livrarilor nu este sters.
    public void replace(long id, long supplierId) {
        jdbc.update("UPDATE COMANDA SET id_furnizor = ? WHERE id_comanda = ?", supplierId, id);
        jdbc.update("DELETE FROM LINIE_COMANDA WHERE id_comanda = ?", id);
    }

    // Insereaza o linie validata de serviciu, fara pret; pretul real va fi introdus la receptie.
    public void addLine(long id, ComandaRequest.Linie line) {
        jdbc.update("""
                INSERT INTO LINIE_COMANDA(id_comanda, id_tip_carburant, cantitate_comandata)
                VALUES(?, ?, ?)
                """, id, line.getCarburantId(), line.getCantitate());
    }

    // Marcheaza comanda anulata dupa blocarea ei; nu sterge antetul sau liniile.
    public void cancel(long id, long stationId) {
        jdbc.update("UPDATE COMANDA SET stare = 'anulata' WHERE id_comanda = ? AND id_statie = ?", id, stationId);
    }
}
