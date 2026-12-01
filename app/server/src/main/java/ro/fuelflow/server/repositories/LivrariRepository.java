package ro.fuelflow.server.repositories;

import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ro.fuelflow.server.dto.livrari.LivrareRequest;
import ro.fuelflow.server.dto.livrari.LivrareResponse;
import ro.fuelflow.server.dto.livrari.ReceptieOptions;

import java.time.LocalDate;
import java.util.List;

// Foloseste Q07/V04 pentru receptie si Q22 pentru istoricul descarcarilor.
@Repository
public class LivrariRepository {

    private final JdbcTemplate jdbc;
    private final SqlInsert inserts;

    // Spring injecteaza JDBC si citirea cheilor generate; niciun SQL de creare comenzi nu este expus.
    public LivrariRepository(JdbcTemplate jdbc, SqlInsert inserts) {
        this.jdbc = jdbc;
        this.inserts = inserts;
    }

    // Returneaza serviciului liniile ramase si rezervoarele compatibile din statia casierului.
    public ReceptieOptions options(long stationId) {
        String orderSql = """
                SELECT v.id_comanda AS comanda_id, v.id_linie_comanda AS linie_id,
                       v.id_tip_carburant AS carburant_id, v.furnizor, v.carburant AS produs,
                       v.data_comanda AS data, v.cantitate_ramasa AS ramas
                FROM v_comenzi_linii v
                JOIN COMANDA c ON c.id_comanda = v.id_comanda
                JOIN FURNIZOR f ON f.id_furnizor = c.id_furnizor
                WHERE v.id_statie = ? AND v.stare = 'plasata'
                  AND v.cantitate_ramasa > 0 AND f.activ = TRUE
                ORDER BY v.data_comanda, v.id_comanda, v.id_linie_comanda
                """;

        String tankSql = """
                SELECT r.id_rezervor AS id, r.numar, r.id_tip_carburant AS carburant_id,
                       t.denumire AS produs, r.capacitate_max - r.stoc_curent AS liber
                FROM REZERVOR r
                JOIN TIP_CARBURANT t ON t.id_tip_carburant = r.id_tip_carburant
                WHERE r.id_statie = ? AND t.activ = TRUE
                ORDER BY r.numar
                """;

        List<ReceptieOptions.ComandaLinie> orders = jdbc.query(
                orderSql, new DataClassRowMapper<>(ReceptieOptions.ComandaLinie.class), stationId);
        List<ReceptieOptions.Rezervor> tanks = jdbc.query(
                tankSql, new DataClassRowMapper<>(ReceptieOptions.Rezervor.class), stationId);

        return new ReceptieOptions(orders, tanks);
    }

    // Blocheaza comanda activa pana se termina receptia; returneaza serviciului daca este eligibila.
    public boolean lockOrder(long orderId, long stationId) {
        String sql = """
                SELECT c.id_comanda
                FROM COMANDA c JOIN FURNIZOR f ON f.id_furnizor = c.id_furnizor
                WHERE c.id_comanda = ? AND c.id_statie = ?
                  AND c.stare = 'plasata' AND f.activ = TRUE
                FOR UPDATE
                """;

        return !jdbc.queryForList(sql, Long.class, orderId, stationId).isEmpty();
    }

    // Evita repetarea aceleiasi receptii pe aceeasi comanda; numerele pot exista la alte comenzi.
    public boolean exists(LivrareRequest request) {
        String sql = "SELECT id_livrare FROM LIVRARE WHERE id_comanda = ? AND nr_aviz = ? AND nr_factura = ?";
        return !jdbc.queryForList(sql, Long.class,
                request.getComandaId(), request.getAviz().strip(), request.getFactura().strip()).isEmpty();
    }

    // Creeaza antetul si returneaza ID-ul catre serviciul care va salva descarcarile.
    public long create(LivrareRequest request) {
        String sql = "INSERT INTO LIVRARE(id_comanda, data_livrare, nr_aviz, nr_factura) VALUES(?, ?, ?, ?)";
        return inserts.execute(sql, request.getComandaId(), request.getData(),
                request.getAviz().strip(), request.getFactura().strip());
    }

    // T03 verifica descarcarea si mareste stocul; T04 inchide comanda complet livrata.
    public void addLine(long deliveryId, LivrareRequest.Linie line) {
        String sql = """
                INSERT INTO LINIE_LIVRARE(
                    id_livrare, id_linie_comanda, id_rezervor, cantitate_primita, pret_achizitie)
                VALUES(?, ?, ?, ?, ?)
                """;

        jdbc.update(sql, deliveryId, line.getLinieComandaId(), line.getRezervorId(),
                line.getCantitate(), line.getPretAchizitie());
    }

    // Returneaza serviciului receptiile statiei din ziua aleasa, grupate dupa antet.
    public List<LivrareResponse> list(long stationId, LocalDate day) {
        String sql = """
                SELECT l.id_livrare AS id, l.id_comanda AS comanda_id, l.data_livrare AS data,
                       f.denumire AS furnizor, l.nr_aviz AS aviz, l.nr_factura AS factura,
                       SUM(ll.cantitate_primita) AS cantitate,
                       SUM(ROUND(ll.cantitate_primita * ll.pret_achizitie, 2)) AS valoare
                FROM LIVRARE l
                JOIN COMANDA c ON c.id_comanda = l.id_comanda
                JOIN FURNIZOR f ON f.id_furnizor = c.id_furnizor
                JOIN LINIE_LIVRARE ll ON ll.id_livrare = l.id_livrare
                WHERE c.id_statie = ? AND l.data_livrare = ?
                GROUP BY l.id_livrare
                ORDER BY l.id_livrare DESC
                """;

        return jdbc.query(sql, new DataClassRowMapper<>(LivrareResponse.class), stationId, day);
    }
}
